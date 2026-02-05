// Configuration file path
const CONFIG_PATH = '/data/adb/modules/privacy_app_filter/webroot/config.json';

// State
let allApps = [];
let enabledApps = new Set();

// Initialize
document.addEventListener('DOMContentLoaded', init);

async function init() {
    try {
        await loadConfig();
        await loadInstalledApps();
        setupEventListeners();
        updateStats();
    } catch (error) {
        showToast('Failed to initialize: ' + error.message, 'error');
    }
}

// Load configuration from file
async function loadConfig() {
    try {
        const result = await ksu.exec('cat ' + CONFIG_PATH);
        if (result.errno === 0 && result.out) {
            const config = JSON.parse(result.out);
            enabledApps = new Set(config.enabled_apps || []);
        }
    } catch (error) {
        // Config file doesn't exist yet, use empty set
        enabledApps = new Set();
    }
}

// Load installed apps using pm command
async function loadInstalledApps() {
    try {
        const result = await ksu.exec('pm list packages -3');
        if (result.errno !== 0) {
            throw new Error('Failed to list packages');
        }

        const packages = result.out
            .split('\n')
            .filter(line => line.startsWith('package:'))
            .map(line => line.replace('package:', '').trim())
            .filter(pkg => pkg.length > 0);

        // Get app labels
        allApps = [];
        for (const pkg of packages) {
            const labelResult = await ksu.exec(`pm dump ${pkg} | grep -A1 "labelRes" | tail -1`);
            let label = pkg.split('.').pop(); // Fallback to last part of package name
            
            if (labelResult.errno === 0 && labelResult.out) {
                const match = labelResult.out.match(/resourceName=([^\s]+)/);
                if (match) {
                    label = match[1];
                }
            }

            allApps.push({
                package: pkg,
                label: label,
                enabled: enabledApps.has(pkg)
            });
        }

        // Sort by label
        allApps.sort((a, b) => a.label.localeCompare(b.label));
        
        renderAppList(allApps);
    } catch (error) {
        showToast('Failed to load apps: ' + error.message, 'error');
    }
}

// Render app list
function renderAppList(apps) {
    const appListEl = document.getElementById('appList');
    
    if (apps.length === 0) {
        appListEl.innerHTML = '<div class="loading">No applications found</div>';
        return;
    }

    appListEl.innerHTML = apps.map(app => `
        <div class="app-item" data-package="${app.package}">
            <div class="app-icon">📱</div>
            <div class="app-info">
                <div class="app-name">${escapeHtml(app.label)}</div>
                <div class="app-package">${escapeHtml(app.package)}</div>
            </div>
            <label class="toggle-switch">
                <input type="checkbox" ${app.enabled ? 'checked' : ''} 
                       data-package="${app.package}">
                <span class="slider"></span>
            </label>
        </div>
    `).join('');

    // Add event listeners to toggles
    appListEl.querySelectorAll('input[type="checkbox"]').forEach(checkbox => {
        checkbox.addEventListener('change', handleToggle);
    });
}

// Handle toggle change
function handleToggle(event) {
    const packageName = event.target.dataset.package;
    
    if (event.target.checked) {
        enabledApps.add(packageName);
    } else {
        enabledApps.delete(packageName);
    }

    updateStats();
}

// Update statistics
function updateStats() {
    document.getElementById('enabledCount').textContent = enabledApps.size;
}

// Save configuration
async function saveConfig() {
    try {
        const config = {
            enabled_apps: Array.from(enabledApps),
            last_updated: new Date().toISOString()
        };

        const jsonStr = JSON.stringify(config, null, 2);
        
        // Write to file using echo and redirection
        const escapedJson = jsonStr.replace(/'/g, "'\\''");
        await ksu.exec(`echo '${escapedJson}' > ${CONFIG_PATH}`);
        
        // Set permissions
        await ksu.exec(`chmod 644 ${CONFIG_PATH}`);

        showToast('Configuration saved successfully', 'success');
    } catch (error) {
        showToast('Failed to save configuration: ' + error.message, 'error');
    }
}

// Setup event listeners
function setupEventListeners() {
    // Search
    document.getElementById('searchInput').addEventListener('input', handleSearch);
    
    // Save button
    document.getElementById('saveBtn').addEventListener('click', saveConfig);
    
    // Reload button
    document.getElementById('reloadBtn').addEventListener('click', () => {
        location.reload();
    });
}

// Handle search
function handleSearch(event) {
    const query = event.target.value.toLowerCase();
    
    const filteredApps = allApps.filter(app => 
        app.label.toLowerCase().includes(query) || 
        app.package.toLowerCase().includes(query)
    );
    
    renderAppList(filteredApps);
}

// Show toast notification
function showToast(message, type = 'info') {
    const toast = document.createElement('div');
    toast.className = `toast ${type}`;
    toast.textContent = message;
    document.body.appendChild(toast);

    setTimeout(() => toast.classList.add('show'), 100);
    
    setTimeout(() => {
        toast.classList.remove('show');
        setTimeout(() => toast.remove(), 300);
    }, 3000);
}

// Escape HTML to prevent XSS
function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

// KernelSU API wrapper (simplified)
// In actual KernelSU WebUI, this is provided by the framework
const ksu = {
    exec: async function(command) {
        // This is a placeholder - KernelSU provides this API
        // For testing purposes, you can mock this
        try {
            const response = await fetch('/api/exec', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ command })
            });
            return await response.json();
        } catch (error) {
            // Fallback for development
            console.log('Exec command:', command);
            return { errno: 0, out: '', err: '' };
        }
    }
};
