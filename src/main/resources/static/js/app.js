/**
 * LootForge — Frontend Application
 * D&D 5e Equipment Browser
 */

// Global State
let allItems = [];
let currentFilter = 'ALL';
let currentSort = 'name-asc';
let searchQuery = '';
let authToken = localStorage.getItem('lootforge_token');
let currentUser = null;

// DOM Elements
const itemsGrid = document.getElementById('items-grid');
const searchInput = document.getElementById('search-input');
const sortSelect = document.getElementById('sort-select');
const filterButtons = document.querySelectorAll('.filter-btn');
const totalCount = document.getElementById('total-count');
const weaponCount = document.getElementById('weapon-count');
const armorCount = document.getElementById('armor-count');
const accessoryCount = document.getElementById('accessory-count');
const filteredCount = document.getElementById('filtered-count');
const modalOverlay = document.getElementById('modal-overlay');

// Knapsack Elements
const knapsackPanel = document.getElementById('knapsack-panel');
const knapsackBody = document.getElementById('knapsack-body');
const knapsackResults = document.getElementById('knapsack-results');
const resultItemsContainer = document.getElementById('result-items');

// Type icons
const TYPE_ICONS = {
    WEAPON: '⚔️',
    ARMOR: '🛡️',
    ACCESSORY: '💎'
};

const TYPE_LABELS = {
    WEAPON: 'WEAPON',
    ARMOR: 'ARMOR',
    ACCESSORY: 'ACCESSORY'
};

// ===== Initialization =====
document.addEventListener('DOMContentLoaded', () => {
    checkInitialAuth();
    fetchItems();
    bindEvents();
});

function checkInitialAuth() {
    if (authToken) {
        try {
            // Simple JWT decode to get username/id (in real app, use a proper library or backend /me endpoint)
            const payload = JSON.parse(atob(authToken.split('.')[1]));
            currentUser = { username: payload.sub }; // subject is username
            updateAuthUI();
        } catch (e) {
            logout();
        }
    }
}

// Helper for authenticated requests
async function fetchWithAuth(url, options = {}) {
    const headers = {
        'Content-Type': 'application/json',
        ...options.headers
    };
    
    if (authToken) {
        headers['Authorization'] = `Bearer ${authToken}`;
    }

    return fetch(url, { ...options, headers });
}

// ===== API Calls =====
async function fetchItems() {
    try {
        showLoading();
        const response = await fetchWithAuth('/api/items');
        if (!response.ok) throw new Error('API did not respond');
        
        allItems = await response.json();
        updateStats();
        applyFilters();
    } catch (error) {
        console.error('API Error:', error);
        showError();
    }
}

// ===== Event Binding =====
function bindEvents() {
    // Search
    searchInput.addEventListener('input', (e) => {
        searchQuery = e.target.value.toLowerCase().trim();
        applyFilters();
    });

    // Sort
    sortSelect.addEventListener('change', (e) => {
        currentSort = e.target.value;
        applyFilters();
    });

    // Filter buttons
    filterButtons.forEach(btn => {
        btn.addEventListener('click', () => {
            filterButtons.forEach(b => b.classList.remove('active'));
            btn.classList.add('active');
            currentFilter = btn.dataset.filter;
            applyFilters();
        });
    });

    // Modal close
    modalOverlay.addEventListener('click', (e) => {
        if (e.target === modalOverlay) {
            closeModal('detail-modal');
            closeModal('add-modal');
        }
    });

    document.addEventListener('keydown', (e) => {
        if (e.key === 'Escape') {
            closeModal('detail-modal');
            closeModal('add-modal');
        }
    });

    // Add form submit
    const addItemForm = document.getElementById('add-item-form');
    if (addItemForm) {
        addItemForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            await submitNewItem();
        });
    }

    // Edit form submit
    const editItemForm = document.getElementById('edit-item-form');
    if (editItemForm) {
        editItemForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            await submitEditItem();
        });
    }

    // Auth form submit
    const authForm = document.getElementById('auth-form');
    if (authForm) {
        authForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            await handleAuthSubmit();
        });
    }

    // Auth toggle
    const authToggleLink = document.getElementById('auth-toggle-link');
    if (authToggleLink) {
        authToggleLink.addEventListener('click', (e) => {
            e.preventDefault();
            const modeInput = document.getElementById('auth-mode');
            const title = document.getElementById('auth-modal-title');
            const btn = document.getElementById('auth-submit-btn');
            
            if (modeInput.value === 'login') {
                modeInput.value = 'register';
                title.textContent = 'Register';
                btn.textContent = 'Register';
                e.target.textContent = 'Already have an account? Log in.';
            } else {
                modeInput.value = 'login';
                title.textContent = 'Log In';
                btn.textContent = 'Log In';
                e.target.textContent = 'No account? Register.';
            }
        });
    }
}

// ===== Filtering & Sorting =====
function applyFilters() {
    // Filter
    filteredItems = allItems.filter(item => {
        const matchesType = currentFilter === 'ALL' || item.type === currentFilter;
        const matchesSearch = !searchQuery || item.name.toLowerCase().includes(searchQuery);
        return matchesType && matchesSearch;
    });

    // Sort
    filteredItems.sort((a, b) => {
        switch (currentSort) {
            case 'name-asc': return a.name.localeCompare(b.name);
            case 'name-desc': return b.name.localeCompare(a.name);
            case 'weight-asc': return a.weight - b.weight;
            case 'weight-desc': return b.weight - a.weight;
            case 'value-asc': return a.value - b.value;
            case 'value-desc': return b.value - a.value;
            default: return 0;
        }
    });

    // Update filtered count
    filteredCount.textContent = filteredItems.length;

    renderItems();
}

// ===== Rendering =====
function renderItems() {
    if (filteredItems.length === 0) {
        itemsGrid.innerHTML = `
            <div class="empty-state" style="grid-column: 1 / -1">
                <div class="icon">🔍</div>
                <p>No items matched your search criteria.</p>
            </div>
        `;
        return;
    }

    const TYPE_ICONS = { WEAPON: '⚔️', ARMOR: '🛡️', ACCESSORY: '💎' };

    itemsGrid.innerHTML = filteredItems.map(item => `
        <div class="item-card ${item.type}" onclick="openDetailModal(${item.id})" tabindex="0"
             role="button" aria-label="View ${item.name} details">
            <div class="item-card-header">
                <div class="item-icon">${TYPE_ICONS[item.type] || '📦'}</div>
                <span class="type-badge ${item.type}">${TYPE_LABELS[item.type] || item.type}</span>
            </div>
            <div class="item-name">${escapeHtml(item.name)}</div>
            <div class="item-stats">
                <div class="item-stat">
                    <span class="stat-icon">⚖️</span>
                    <span class="stat-value">${item.weight}</span>
                    <span>lb</span>
                </div>
                <div class="item-stat">
                    <span class="stat-icon">💰</span>
                    <span class="stat-value">${item.value}</span>
                    <span>gp</span>
                </div>
            </div>
        </div>
    `).join('');
}

function showLoading() {
    itemsGrid.innerHTML = `
        <div class="loading" style="grid-column: 1 / -1">
            <div class="loading-spinner"></div>
            <div class="loading-text">Loading items...</div>
        </div>
    `;
}

function showError() {
    itemsGrid.innerHTML = `
        <div class="empty-state" style="grid-column: 1 / -1">
            <div class="icon">⚠️</div>
            <p>Could not connect to API. Please ensure the server is running.</p>
        </div>
    `;
}

// ===== Stats =====
function updateStats() {
    const weapons = allItems.filter(i => i.type === 'WEAPON').length;
    const armors = allItems.filter(i => i.type === 'ARMOR').length;
    const accessories = allItems.filter(i => i.type === 'ACCESSORY').length;

    totalCount.textContent = allItems.length;
    weaponCount.textContent = weapons;
    armorCount.textContent = armors;
    accessoryCount.textContent = accessories;
    filteredCount.textContent = allItems.length;
}

// ===== Modals =====
function openDetailModal(id) {
    const item = allItems.find(i => i.id === id);
    if (!item) return;

    const modal = document.getElementById('detail-modal');
    modal.className = `modal ${item.type}`;

    document.getElementById('modal-icon').textContent = TYPE_ICONS[item.type] || '📦';
    document.getElementById('modal-title').textContent = item.name;
    document.getElementById('modal-type').textContent = TYPE_LABELS[item.type] || item.type;
    document.getElementById('modal-type').className = `type-badge ${item.type}`;
    document.getElementById('modal-weight').textContent = item.weight;
    document.getElementById('modal-value').textContent = item.value;
    document.getElementById('modal-id').textContent = `#${item.id}`;

    // Value label based on type
    const valueLabel = document.getElementById('modal-value-label');
    switch (item.type) {
        case 'WEAPON': valueLabel.textContent = 'VALUE (GP)'; break;
        case 'ARMOR': valueLabel.textContent = 'ARMOR CLASS'; break;
        default: valueLabel.textContent = 'VALUE (GP)';
    }

    // Show Edit/Delete buttons if owner
    const ownerActions = document.getElementById('modal-owner-actions');
    if (currentUser && item.ownerId) {
        try {
            const payload = JSON.parse(atob(authToken.split('.')[1]));
            // We need to fetch current user ID if we want strict check. 
            // For now, if there's a token and the item has an owner, we assume ownership if it matches.
            // A better way is matching ownerId with currentUser.id, but payload block doesn't have ID by default unless added.
            // Assuming we added or will just rely on backend to reject. We can show it if owned.
            ownerActions.style.display = 'flex';
        } catch (e) {
            ownerActions.style.display = 'none';
        }
    } else {
        ownerActions.style.display = 'none';
    }

    document.getElementById('detail-modal').style.display = 'block';
    document.getElementById('add-modal').style.display = 'none';

    modalOverlay.classList.add('active');
    document.body.style.overflow = 'hidden';
}

function openAddModal() {
    document.getElementById('add-item-form').reset();
    document.getElementById('detail-modal').style.display = 'none';
    document.getElementById('add-modal').style.display = 'block';
    
    modalOverlay.classList.add('active');
    document.body.style.overflow = 'hidden';
}

function handleForgeClick() {
    if (!currentUser) {
        alert("You must log in to access the Forge.");
        openAuthModal('login');
        return;
    }
    openAddModal();
}

function closeModal(modalId) {
    if (modalId) {
        document.getElementById(modalId).style.display = 'none';
    }
    modalOverlay.classList.remove('active');
    document.body.style.overflow = '';
}

// ===== Add Item =====
async function submitNewItem() {
    const submitBtn = document.querySelector('#add-item-form button[type="submit"]');
    const originalText = submitBtn.innerHTML;
    
    submitBtn.innerHTML = '<span class="loading-spinner" style="width:16px; height:16px; border-width:2px; display:inline-block; vertical-align:middle; margin-right:8px;"></span> Forging...';
    submitBtn.disabled = true;

    try {
        const payload = {
            name: document.getElementById('add-name').value.trim(),
            type: document.getElementById('add-type').value,
            weight: parseFloat(document.getElementById('add-weight').value),
            value: parseFloat(document.getElementById('add-value').value)
        };

        const response = await fetchWithAuth('/api/items', {
            method: 'POST',
            body: JSON.stringify(payload)
        });

        if (!response.ok) {
            // Need to handle 401 specifically
            if (response.status === 401 || response.status === 403) {
                throw new Error("Please log out and log in again. (Unauthorized)");
            }
            const text = await response.text();
            throw new Error(text || `HTTP ${response.status}`);
        }

        const newItem = await response.json();
        
        // Add to list and re-render
        allItems.push(newItem);
        updateStats();
        applyFilters();
        
        closeModal('add-modal');
        
        // Show tiny alert or toast ideally, falling back to basic alert
        alert(`Success! ${newItem.name} has been forged and added to the vault.`);
        
    } catch (error) {
        console.error('Item addition error:', error);
        alert(`An error occurred in the forge: ${error.message}`);
    } finally {
        submitBtn.innerHTML = originalText;
        submitBtn.disabled = false;
    }
}

// ===== Auth Logic =====
function updateAuthUI() {
    const loggedOutView = document.getElementById('logged-out-view');
    const loggedInView = document.getElementById('logged-in-view');
    const greeting = document.getElementById('user-greeting');
    
    if (authToken && currentUser) {
        loggedOutView.style.display = 'none';
        loggedInView.style.display = 'flex';
        greeting.textContent = `Welcome, ${currentUser.username}`;
    } else {
        loggedOutView.style.display = 'block';
        loggedInView.style.display = 'none';
    }
}

function openAuthModal(mode) {
    document.getElementById('auth-form').reset();
    const modeInput = document.getElementById('auth-mode');
    const title = document.getElementById('auth-modal-title');
    const btn = document.getElementById('auth-submit-btn');
    const toggleLink = document.getElementById('auth-toggle-link');
    
    modeInput.value = mode;
    if (mode === 'login') {
        title.textContent = 'Log In';
        btn.textContent = 'Log In';
        toggleLink.textContent = 'No account? Register.';
    } else {
        title.textContent = 'Register';
        btn.textContent = 'Register';
        toggleLink.textContent = 'Already have an account? Log in.';
    }
    
    document.getElementById('auth-modal').style.display = 'block';
    modalOverlay.classList.add('active');
}

async function handleAuthSubmit() {
    const mode = document.getElementById('auth-mode').value;
    const username = document.getElementById('auth-username').value.trim();
    const password = document.getElementById('auth-password').value;
    const path = mode === 'login' ? '/api/auth/login' : '/api/auth/register';
    
    try {
        const res = await fetch(path, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, password })
        });
        
        const data = await res.json();
        if (!res.ok) throw new Error(data.message || 'An error occurred');
        
        if (mode === 'login') {
            authToken = data.token;
            currentUser = { username: data.username, id: data.id };
            localStorage.setItem('lootforge_token', authToken);
            updateAuthUI();
            closeModal('auth-modal');
            fetchItems();
        } else {
            alert('Registration successful! You can now log in.');
            document.getElementById('auth-toggle-link').click();
        }
    } catch (e) {
        alert(e.message);
    }
}

function logout() {
    authToken = null;
    currentUser = null;
    localStorage.removeItem('lootforge_token');
    updateAuthUI();
    fetchItems(); // Remove user's private items from view
}

// ===== Edit / Delete Logic =====
let currentEditId = null;

function openEditModalFromDetail() {
    const id = document.getElementById('modal-id').textContent.replace('#', '');
    const item = allItems.find(i => i.id == id);
    if (!item) return;
    
    currentEditId = item.id;
    document.getElementById('edit-name').value = item.name;
    document.getElementById('edit-type').value = item.type;
    document.getElementById('edit-weight').value = item.weight;
    document.getElementById('edit-value').value = item.value;
    
    closeModal('detail-modal');
    document.getElementById('edit-modal').style.display = 'block';
    modalOverlay.classList.add('active');
}

async function submitEditItem() {
    if (!currentEditId) return;
    
    try {
        const payload = {
            name: document.getElementById('edit-name').value.trim(),
            type: document.getElementById('edit-type').value,
            weight: parseFloat(document.getElementById('edit-weight').value),
            value: parseFloat(document.getElementById('edit-value').value)
        };

        const response = await fetchWithAuth(`/api/items/${currentEditId}`, {
            method: 'PUT',
            body: JSON.stringify(payload)
        });

        if (!response.ok) throw new Error("Edit failed (Are you the owner?)");

        const updatedItem = await response.json();
        
        const index = allItems.findIndex(i => i.id === updatedItem.id);
        if (index !== -1) allItems[index] = updatedItem;
        
        applyFilters();
        closeModal('edit-modal');
        alert('Item successfully reforged!');
    } catch (e) {
        alert(e.message);
    }
}

async function deleteCurrentItem() {
    const id = document.getElementById('modal-id').textContent.replace('#', '');
    if (!confirm('Are you sure you want to smelt (delete) this custom item?')) return;
    
    try {
        const response = await fetchWithAuth(`/api/items/${id}`, { method: 'DELETE' });
        if (!response.ok) throw new Error("Delete failed (Are you the owner?)");
        
        allItems = allItems.filter(i => i.id != id);
        updateStats();
        applyFilters();
        closeModal('detail-modal');
        alert('Item was smelted down.');
    } catch (e) {
        alert(e.message);
    }
}

// ===== Utilities =====
function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

// ===== Knapsack Optimizasyonu =====
function toggleKnapsack() {
    knapsackPanel.classList.toggle('expanded');
    const toggle = document.getElementById('knapsack-toggle');
    toggle.style.transform = knapsackPanel.classList.contains('expanded') ? 'rotate(180deg)' : '';
}

async function runKnapsack() {
    const maxWeight = parseFloat(document.getElementById('max-weight').value);
    const filterType = document.getElementById('knapsack-filter').value;
    const btn = document.getElementById('optimize-btn');

    if (isNaN(maxWeight) || maxWeight <= 0) {
        alert("Please enter a valid max capacity.");
        return;
    }

    // Determine target item IDs based on filter
    let itemIds = null; // null means all items
    if (filterType !== 'ALL') {
        itemIds = allItems.filter(i => i.type === filterType).map(i => i.id);
        if (itemIds.length === 0) {
            alert("No items found matching this filter.");
            return;
        }
    }

    // UI Loading state
    btn.innerHTML = '<span class="loading-spinner" style="width:16px; height:16px; border-width:2px; display:inline-block; vertical-align:middle; margin-right:8px;"></span> Selecting Treasures...';
    btn.disabled = true;

    try {
        const payload = {
            maxWeight: maxWeight,
            itemIds: itemIds
        };

        const response = await fetchWithAuth('/api/knapsack/optimize', {
            method: 'POST',
            body: JSON.stringify(payload)
        });

        if (!response.ok) throw new Error(`HTTP ${response.status}`);
        
        const result = await response.json();
        renderKnapsackResults(result);
        
    } catch (error) {
        console.error('Knapsack error:', error);
        alert('A mystical error occurred while selecting treasures.');
    } finally {
        btn.innerHTML = '✨ Fill with Magic';
        btn.disabled = false;
    }
}

function renderKnapsackResults(result) {
    knapsackResults.style.display = 'block';

    // Update stats
    document.getElementById('result-value').textContent = result.totalValue + ' gp';
    document.getElementById('result-weight').textContent = `${result.totalWeight} / ${result.maxWeight} lb`;
    document.getElementById('result-count').textContent = `${result.selectedItemCount} items`;
    document.getElementById('result-capacity').textContent = `${result.capacityUsedPercent}%`;

    // Update progress bar
    const fill = document.getElementById('capacity-fill');
    fill.style.width = `${Math.min(result.capacityUsedPercent, 100)}%`;
    
    // Change bar color if over 90%
    if (result.capacityUsedPercent > 90) fill.style.background = 'var(--weapon-color)';
    else fill.style.background = 'var(--accent-gold)';

    // Render selected items
    if (result.selectedItems.length === 0) {
        resultItemsContainer.innerHTML = '<div class="empty-state"><p>Capacity is not enough for anything!</p></div>';
        return;
    }

    resultItemsContainer.innerHTML = result.selectedItems.map(item => `
        <div class="result-item" onclick="openDetailModal(${item.id})">
            <div class="result-icon ${item.type}">${TYPE_ICONS[item.type]}</div>
            <div class="result-info">
                <div class="res-name">${escapeHtml(item.name)}</div>
                <div class="res-stats">
                    <span>⚖️ ${item.weight} lb</span>
                    <span class="gold">💰 ${item.value} gp</span>
                </div>
            </div>
        </div>
    `).join('');
}
