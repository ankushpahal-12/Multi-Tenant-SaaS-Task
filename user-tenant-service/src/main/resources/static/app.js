// SaaS Task & Workflow Engine UI Controller

const USER_TENANT_URL = 'http://localhost:8081';
const TASK_WORKFLOW_URL = 'http://localhost:8082';
const NOTIFICATION_AUDIT_URL = 'http://localhost:8083';

// Current State variables
let authState = {
    token: localStorage.getItem('token') || null,
    email: localStorage.getItem('email') || null,
    fullName: localStorage.getItem('fullName') || null,
    role: localStorage.getItem('role') || null,
    tenantId: localStorage.getItem('tenantId') || null,
    tenantName: localStorage.getItem('tenantName') || null
};

let activeTab = 'tasks';
let workflowsCached = [];

// Initialize Page
document.addEventListener('DOMContentLoaded', () => {
    checkAuth();
});

// Authentication Checker
function checkAuth() {
    if (authState.token) {
        document.getElementById('auth-container').classList.add('hidden');
        document.getElementById('dashboard-container').classList.remove('hidden');
        
        // Populate Sidebar Profile Info
        document.getElementById('sidebar-tenant-name').innerText = authState.tenantName || 'No Tenant';
        document.getElementById('sidebar-user-name').innerText = authState.fullName || 'User';
        document.getElementById('sidebar-user-role').innerText = authState.role || 'MEMBER';
        
        // Hide "Register User" panel if logged-in user is not an ADMIN or MANAGER
        const regPanel = document.getElementById('register-user-panel');
        if (regPanel) {
            if (authState.role === 'ADMIN' || authState.role === 'MANAGER') {
                regPanel.classList.remove('hidden');
            } else {
                regPanel.classList.add('hidden');
            }
        }

        switchTab(activeTab);
    } else {
        document.getElementById('auth-container').classList.remove('hidden');
        document.getElementById('dashboard-container').classList.add('hidden');
    }
}

// Authentication Forms Toggle
function switchAuthTab(tab) {
    const loginTab = document.getElementById('tab-login');
    const signupTab = document.getElementById('tab-signup');
    const loginForm = document.getElementById('form-login');
    const signupForm = document.getElementById('form-signup');
    const subtitle = document.getElementById('auth-subtitle');
    
    hideAuthAlert();

    if (tab === 'login') {
        loginTab.classList.add('active');
        signupTab.classList.remove('active');
        loginForm.classList.remove('hidden');
        signupForm.classList.add('hidden');
        subtitle.innerText = 'Sign in to manage your tenant\'s workflow tasks';
    } else {
        loginTab.classList.remove('active');
        signupTab.classList.add('active');
        loginForm.classList.add('hidden');
        signupForm.classList.remove('hidden');
        subtitle.innerText = 'Register your company and admin account';
    }
}

// Toggle fields for Admin vs User signup
function toggleSignupType(type) {
    const tenantSec = document.getElementById('signup-tenant-section');
    const joinSec = document.getElementById('signup-join-section');
    const submitBtn = document.getElementById('btn-signup-submit');
    
    if (type === 'admin') {
        tenantSec.classList.remove('hidden');
        joinSec.classList.add('hidden');
        submitBtn.innerText = 'Create Tenant & Account';
    } else {
        tenantSec.classList.add('hidden');
        joinSec.classList.remove('hidden');
        submitBtn.innerText = 'Register Account';
    }
}

// =================================================================
// AUTHENTICATION LOGIC
// =================================================================

// 1. Sign In
async function handleLogin(e) {
    e.preventDefault();
    hideAuthAlert();
    
    const email = document.getElementById('login-email').value;
    const password = document.getElementById('login-password').value;
    
    try {
        const response = await fetch(`${USER_TENANT_URL}/api/auth/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ email, password })
        });
        
        const data = await response.json();
        if (!response.ok) {
            throw new Error(data.error || 'Invalid credentials');
        }
        
        // Store session
        localStorage.setItem('token', data.token);
        localStorage.setItem('email', data.email);
        localStorage.setItem('fullName', data.fullName);
        localStorage.setItem('role', data.role);
        localStorage.setItem('tenantId', data.tenantId);
        localStorage.setItem('tenantName', data.tenantName);
        
        // Update local state
        authState = {
            token: data.token,
            email: data.email,
            fullName: data.fullName,
            role: data.role,
            tenantId: data.tenantId,
            tenantName: data.tenantName
        };
        
        // Clear inputs
        document.getElementById('form-login').reset();
        
        checkAuth();
    } catch (err) {
        showAuthAlert(err.message, 'error');
    }
}

// 2. Sign Up (Create Tenant + Admin User OR Register Regular User under Existing Tenant)
async function handleSignup(e) {
    e.preventDefault();
    hideAuthAlert();
    
    const signupType = document.querySelector('input[name="signup-role"]:checked').value;
    
    const fullName = document.getElementById('signup-user-name').value;
    const email = document.getElementById('signup-user-email').value;
    const password = document.getElementById('signup-user-password').value;
    
    try {
        let tenantId;
        let role;
        
        if (signupType === 'admin') {
            const tenantName = document.getElementById('signup-tenant-name').value;
            const tenantDomain = document.getElementById('signup-tenant-domain').value;
            
            if (!tenantName || !tenantDomain || !fullName || !email || !password) {
                showAuthAlert('Please fill out all fields', 'error');
                return;
            }
            
            // Step A: Create Tenant
            const tenantResponse = await fetch(`${USER_TENANT_URL}/api/tenants`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ name: tenantName, domain: tenantDomain })
            });
            
            const tenantData = await tenantResponse.json();
            if (!tenantResponse.ok) {
                throw new Error(tenantData.error || 'Failed to create Tenant');
            }
            
            tenantId = tenantData.id;
            role = 'ADMIN';
        } else {
            const joinTenantId = document.getElementById('signup-join-tenant-id').value;
            const joinRole = document.getElementById('signup-join-role').value;
            
            if (!joinTenantId || !joinRole || !fullName || !email || !password) {
                showAuthAlert('Please fill out all fields', 'error');
                return;
            }
            
            tenantId = parseInt(joinTenantId);
            role = joinRole;
        }
        
        // Step B: Create User Account
        const userResponse = await fetch(`${USER_TENANT_URL}/api/auth/register`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ email, password, fullName, role, tenantId })
        });
        
        const userData = await userResponse.json();
        if (!userResponse.ok) {
            let errorMsg = 'User registration failed';
            if (userData.error) {
                errorMsg = userData.error;
            } else if (typeof userData === 'object') {
                errorMsg = Object.values(userData).join(', ');
            }
            throw new Error(errorMsg);
        }
        
        // Step C: Perform login automatically
        const loginResponse = await fetch(`${USER_TENANT_URL}/api/auth/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ email, password })
        });
        
        const loginData = await loginResponse.json();
        if (!loginResponse.ok) {
            throw new Error(loginData.error || 'Account created, but login failed');
        }
        
        // Store session
        localStorage.setItem('token', loginData.token);
        localStorage.setItem('email', loginData.email);
        localStorage.setItem('fullName', loginData.fullName);
        localStorage.setItem('role', loginData.role);
        localStorage.setItem('tenantId', loginData.tenantId);
        localStorage.setItem('tenantName', loginData.tenantName);
        
        authState = {
            token: loginData.token,
            email: loginData.email,
            fullName: loginData.fullName,
            role: loginData.role,
            tenantId: loginData.tenantId,
            tenantName: loginData.tenantName
        };
        
        document.getElementById('form-signup').reset();
        toggleSignupType('admin'); // Reset fields in UI
        checkAuth();
        
    } catch (err) {
        showAuthAlert(err.message, 'error');
    }
}

// 3. Logout
function handleLogout() {
    localStorage.clear();
    authState = {
        token: null,
        email: null,
        fullName: null,
        role: null,
        tenantId: null,
        tenantName: null
    };
    checkAuth();
}

// =================================================================
// TAB CONTROLS & API ACTIONS
// =================================================================

function switchTab(tabId) {
    activeTab = tabId;
    
    // Toggle Nav Items Active State
    const navItems = document.querySelectorAll('.nav-item');
    navItems.forEach(item => {
        item.classList.remove('active');
        if (item.getAttribute('onclick').includes(tabId)) {
            item.classList.add('active');
        }
    });
    
    // Toggle Content Views
    const panels = document.querySelectorAll('.tab-panel');
    panels.forEach(panel => {
        panel.classList.add('hidden');
    });
    document.getElementById(`tab-content-${tabId}`).classList.remove('hidden');
    
    // Update Header Text
    const titles = {
        'tasks': 'Tasks Board',
        'workflows': 'Workflows Configuration',
        'users': 'Users & Tenant Management',
        'audits': 'Compliance Audit Ledger',
        'notifications': 'Notification Dispatch Logs'
    };
    document.getElementById('content-title').innerText = titles[tabId];
    
    // Update Global Button Action name
    const globalBtn = document.getElementById('btn-global-action');
    if (tabId === 'tasks') {
        globalBtn.classList.remove('hidden');
        globalBtn.innerText = '+ Create Task';
    } else if (tabId === 'workflows') {
        globalBtn.classList.add('hidden');
    } else if (tabId === 'users') {
        globalBtn.classList.add('hidden');
    } else if (tabId === 'audits') {
        globalBtn.classList.remove('hidden');
        globalBtn.innerText = '↻ Refresh Audits';
    } else if (tabId === 'notifications') {
        globalBtn.classList.remove('hidden');
        globalBtn.innerText = '↻ Refresh Notifications';
    }
    
    // Fetch Tab Data
    hideDashboardAlert();
    if (tabId === 'tasks') {
        loadWorkflowsAndTasks();
    } else if (tabId === 'workflows') {
        loadWorkflows();
    } else if (tabId === 'users') {
        loadTenantProfile();
    } else if (tabId === 'audits') {
        loadAuditLogs();
    } else if (tabId === 'notifications') {
        loadNotifications();
    }
}

// Trigger Global Action Button (Top-Right Nav)
function triggerGlobalAction() {
    if (activeTab === 'tasks') {
        openTaskModal();
    } else if (activeTab === 'audits') {
        loadAuditLogs();
    } else if (activeTab === 'notifications') {
        loadNotifications();
    }
}

// =================================================================
// TAB 1: KANBAN TASKS BOARD
// =================================================================

async function loadWorkflowsAndTasks() {
    try {
        const response = await fetch(`${TASK_WORKFLOW_URL}/api/workflows`, {
            headers: { 'Authorization': `Bearer ${authState.token}` }
        });
        
        if (!response.ok) {
            throw new Error('Could not retrieve workflows');
        }
        
        const wfs = await response.json();
        workflowsCached = wfs;
        
        const filterSelect = document.getElementById('filter-workflow-select');
        filterSelect.innerHTML = '';
        
        if (wfs.length === 0) {
            document.getElementById('kanban-board-container').innerHTML = `
                <div class="kanban-empty">No workflows defined yet. Go to "Workflows" tab to configure one!</div>
            `;
            return;
        }
        
        wfs.forEach(wf => {
            const option = document.createElement('option');
            option.value = wf.id;
            option.innerText = wf.name;
            filterSelect.appendChild(option);
        });
        
        loadTasksByWorkflow();
    } catch (err) {
        showDashboardAlert(err.message, 'error');
    }
}

async function loadTasksByWorkflow() {
    const filterSelect = document.getElementById('filter-workflow-select');
    const workflowId = filterSelect.value;
    if (!workflowId) return;
    
    const activeWorkflow = workflowsCached.find(w => w.id == workflowId);
    if (!activeWorkflow) return;
    
    try {
        const response = await fetch(`${TASK_WORKFLOW_URL}/api/tasks`, {
            headers: { 'Authorization': `Bearer ${authState.token}` }
        });
        
        if (!response.ok) {
            throw new Error('Failed to retrieve tasks');
        }
        
        const allTasks = await response.json();
        // Filter tasks belonging only to selected workflow
        const workflowTasks = allTasks.filter(t => t.workflow.id == workflowId);
        
        const container = document.getElementById('kanban-board-container');
        container.innerHTML = '';
        
        // Render Columns based on workflow states
        activeWorkflow.states.forEach(state => {
            const columnDiv = document.createElement('div');
            columnDiv.className = 'kanban-column';
            
            const tasksInState = workflowTasks.filter(t => t.currentState === state);
            
            columnDiv.innerHTML = `
                <div class="kanban-column-header">
                    <span class="kanban-column-title">📌 ${state}</span>
                    <span class="kanban-task-count">${tasksInState.length}</span>
                </div>
                <div class="kanban-tasks-list" id="col-tasks-${state}"></div>
            `;
            
            container.appendChild(columnDiv);
            
            const tasksListContainer = document.getElementById(`col-tasks-${state}`);
            
            if (tasksInState.length === 0) {
                tasksListContainer.innerHTML = '<div style="font-size:0.75rem; color:var(--text-muted); text-align:center; padding:10px;">Empty Column</div>';
            } else {
                tasksInState.forEach(task => {
                    const card = document.createElement('div');
                    card.className = 'task-card';
                    
                    // Create Dropdown for state transitions
                    let selectOptions = `<option value="" disabled selected>Move to State...</option>`;
                    activeWorkflow.states.forEach(s => {
                        if (s !== state) {
                            selectOptions += `<option value="${s}">${s}</option>`;
                        }
                    });
                    
                    card.innerHTML = `
                        <h5>${task.title}</h5>
                        <p>${task.description || 'No description provided.'}</p>
                        <div class="task-card-meta">
                            <span class="task-assignee">👤 ${task.assigneeEmail || 'Unassigned'}</span>
                            <span class="task-creator">By: ${task.creatorEmail.split('@')[0]}</span>
                        </div>
                        <div class="task-actions-row">
                            <select class="task-select-transition" onchange="handleTaskTransition(${task.id}, this)">
                                ${selectOptions}
                            </select>
                        </div>
                    `;
                    tasksListContainer.appendChild(card);
                });
            }
        });
    } catch (err) {
        showDashboardAlert(err.message, 'error');
    }
}

// Transition Task Status
async function handleTaskTransition(taskId, selectElement) {
    const targetState = selectElement.value;
    if (!targetState) return;
    
    try {
        const response = await fetch(`${TASK_WORKFLOW_URL}/api/tasks/${taskId}/transition`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${authState.token}`
            },
            body: JSON.stringify({ state: targetState })
        });
        
        const data = await response.json();
        if (!response.ok) {
            throw new Error(data.error || 'Failed to shift task status');
        }
        
        showDashboardAlert(`Task status successfully updated to: ${targetState}`, 'success');
        loadTasksByWorkflow();
    } catch (err) {
        showDashboardAlert(err.message, 'error');
        selectElement.value = ''; // Reset select
    }
}

// Create Task Dialog Controls
function openTaskModal() {
    if (workflowsCached.length === 0) {
        showDashboardAlert('You must configure at least one Workflow before creating a task!', 'error');
        return;
    }
    
    const select = document.getElementById('modal-wf-select');
    select.innerHTML = '';
    workflowsCached.forEach(wf => {
        const option = document.createElement('option');
        option.value = wf.id;
        option.innerText = wf.name;
        select.appendChild(option);
    });
    
    document.getElementById('modal-task').classList.remove('hidden');
}

function closeTaskModal() {
    document.getElementById('modal-task').classList.add('hidden');
    document.getElementById('modal-task').querySelector('form').reset();
}

async function handleCreateTask(e) {
    e.preventDefault();
    
    const title = document.getElementById('task-title').value;
    const description = document.getElementById('task-desc').value;
    const workflowId = document.getElementById('modal-wf-select').value;
    const assigneeEmail = document.getElementById('task-assignee').value;
    
    try {
        const response = await fetch(`${TASK_WORKFLOW_URL}/api/tasks`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${authState.token}`
            },
            body: JSON.stringify({ title, description, workflowId, assigneeEmail })
        });
        
        const data = await response.json();
        if (!response.ok) {
            throw new Error(data.error || 'Failed to create task');
        }
        
        closeTaskModal();
        showDashboardAlert('Task created successfully!', 'success');
        loadTasksByWorkflow();
    } catch (err) {
        showDashboardAlert(err.message, 'error');
    }
}

// =================================================================
// TAB 2: WORKFLOWS CONFIGURATION
// =================================================================

async function loadWorkflows() {
    try {
        const response = await fetch(`${TASK_WORKFLOW_URL}/api/workflows`, {
            headers: { 'Authorization': `Bearer ${authState.token}` }
        });
        
        const data = await response.json();
        const container = document.getElementById('workflows-list');
        container.innerHTML = '';
        
        if (data.length === 0) {
            container.innerHTML = '<div style="color:var(--text-muted); font-size:0.9rem;">No active workflows created. Create one on the left!</div>';
            return;
        }
        
        data.forEach(wf => {
            const card = document.createElement('div');
            card.className = 'workflow-item-card';
            
            let pillsHtml = '';
            wf.states.forEach(s => {
                pillsHtml += `<span class="state-pill">${s}</span>`;
            });
            
            card.innerHTML = `
                <h4>${wf.name}</h4>
                <div class="state-pills-row">${pillsHtml}</div>
            `;
            container.appendChild(card);
        });
    } catch (err) {
        showDashboardAlert(err.message, 'error');
    }
}

async function handleCreateWorkflow(e) {
    e.preventDefault();
    
    const name = document.getElementById('wf-name').value;
    const statesRaw = document.getElementById('wf-states').value;
    
    const states = statesRaw.split(',').map(s => s.trim().toUpperCase()).filter(s => s.length > 0);
    
    if (states.length === 0) {
        showDashboardAlert('Please enter at least one valid state', 'error');
        return;
    }
    
    try {
        const response = await fetch(`${TASK_WORKFLOW_URL}/api/workflows`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${authState.token}`
            },
            body: JSON.stringify({ name, states })
        });
        
        const data = await response.json();
        if (!response.ok) {
            throw new Error(data.error || 'Failed to create workflow');
        }
        
        document.getElementById('wf-name').value = '';
        document.getElementById('wf-states').value = '';
        
        showDashboardAlert('Workflow configured successfully!', 'success');
        loadWorkflows();
    } catch (err) {
        showDashboardAlert(err.message, 'error');
    }
}

// =================================================================
// TAB 3: USERS & TENANTS MANAGEMENT
// =================================================================

async function loadTenantProfile() {
    try {
        // Fetch Tenant Info
        const response = await fetch(`${USER_TENANT_URL}/api/tenants/${authState.tenantId}`, {
            headers: { 'Authorization': `Bearer ${authState.token}` }
        });
        
        const tenant = await response.json();
        
        const container = document.getElementById('tenant-profile-details');
        container.innerHTML = `
            <div class="profile-row">
                <span class="profile-label">Tenant ID</span>
                <span class="profile-value">#${tenant.id}</span>
            </div>
            <div class="profile-row">
                <span class="profile-label">Company Name</span>
                <span class="profile-value">${tenant.name}</span>
            </div>
            <div class="profile-row">
                <span class="profile-label">Domain</span>
                <span class="profile-value">${tenant.domain}</span>
            </div>
            <div class="profile-row">
                <span class="profile-label">Workspace Path</span>
                <span class="profile-value" style="font-family:monospace; font-size:0.75rem;">C:\\Users\\ankus\\Desktop\\New folder (8)</span>
            </div>
        `;
    } catch (err) {
        showDashboardAlert(err.message, 'error');
    }
}

// Create Member User inside Tenant
async function handleCreateUser(e) {
    e.preventDefault();
    
    const email = document.getElementById('usr-email').value;
    const password = document.getElementById('usr-password').value;
    const fullName = document.getElementById('usr-name').value;
    const role = document.getElementById('usr-role').value;
    
    try {
        const response = await fetch(`${USER_TENANT_URL}/api/auth/register`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${authState.token}`
            },
            body: JSON.stringify({
                email,
                password,
                fullName,
                role,
                tenantId: authState.tenantId
            })
        });
        
        const data = await response.json();
        if (!response.ok) {
            throw new Error(data.error || 'Failed to create user');
        }
        
        document.getElementById('usr-email').value = '';
        document.getElementById('usr-password').value = '';
        document.getElementById('usr-name').value = '';
        
        showDashboardAlert(`Successfully registered user ${data.fullName} as ${data.role}!`, 'success');
    } catch (err) {
        showDashboardAlert(err.message, 'error');
    }
}

// =================================================================
// TAB 4: COMPLIANCE AUDIT LOGS
// =================================================================

async function loadAuditLogs() {
    try {
        const response = await fetch(`${NOTIFICATION_AUDIT_URL}/api/audits?tenantId=${authState.tenantId}`, {
            headers: { 'Authorization': `Bearer ${authState.token}` }
        });
        
        const logs = await response.json();
        const tbody = document.getElementById('table-body-audits');
        tbody.innerHTML = '';
        
        if (logs.length === 0) {
            tbody.innerHTML = '<tr><td colspan="4" style="text-align:center; color:var(--text-muted);">No compliance audit actions recorded yet.</td></tr>';
            return;
        }
        
        // Sort logs descending by timestamp
        logs.sort((a,b) => new Date(b.timestamp) - new Date(a.timestamp));
        
        logs.forEach(log => {
            const tr = document.createElement('tr');
            const time = new Date(log.timestamp).toLocaleString();
            
            tr.innerHTML = `
                <td style="color:var(--text-secondary);">${time}</td>
                <td><span class="action-badge ${log.action}">${log.action}</span></td>
                <td style="font-weight:500;">${log.userEmail}</td>
                <td style="color:var(--text-secondary); max-width: 400px; overflow-wrap: break-word;">${log.details}</td>
            `;
            tbody.appendChild(tr);
        });
    } catch (err) {
        showDashboardAlert(err.message, 'error');
    }
}

// =================================================================
// TAB 5: NOTIFICATION LOGS
// =================================================================

async function loadNotifications() {
    try {
        const response = await fetch(`${NOTIFICATION_AUDIT_URL}/api/notifications?tenantId=${authState.tenantId}`, {
            headers: { 'Authorization': `Bearer ${authState.token}` }
        });
        
        const logs = await response.json();
        const tbody = document.getElementById('table-body-notifications');
        tbody.innerHTML = '';
        
        if (logs.length === 0) {
            tbody.innerHTML = '<tr><td colspan="4" style="text-align:center; color:var(--text-muted);">No notification dispatches captured yet.</td></tr>';
            return;
        }
        
        logs.sort((a,b) => new Date(b.sentAt) - new Date(a.sentAt));
        
        logs.forEach(log => {
            const tr = document.createElement('tr');
            const time = new Date(log.sentAt).toLocaleString();
            
            tr.innerHTML = `
                <td style="color:var(--text-secondary);">${time}</td>
                <td style="font-weight:500;">${log.recipient}</td>
                <td><span class="channel-badge">${log.type}</span></td>
                <td style="color:var(--text-secondary); max-width: 400px; overflow-wrap: break-word;">${log.message}</td>
            `;
            tbody.appendChild(tr);
        });
    } catch (err) {
        showDashboardAlert(err.message, 'error');
    }
}

// =================================================================
// ALERT HANDLING UTILITIES
// =================================================================

function showAuthAlert(msg, type) {
    const el = document.getElementById('auth-alert');
    el.innerText = msg;
    el.className = `alert alert-${type}`;
    el.classList.remove('hidden');
}

function hideAuthAlert() {
    document.getElementById('auth-alert').classList.add('hidden');
}

function showDashboardAlert(msg, type) {
    const el = document.getElementById('dashboard-alert');
    el.innerText = msg;
    el.className = `alert alert-${type}`;
    el.classList.remove('hidden');
    
    // Auto hide after 5 seconds
    setTimeout(() => {
        el.classList.add('hidden');
    }, 5000);
}

function hideDashboardAlert() {
    document.getElementById('dashboard-alert').classList.add('hidden');
}
