// Privacy App Filter WebUI - Using kernelsu-alt
import { exec, listPackages, getPackagesInfo } from 'kernelsu-alt';

const TARGET_FILE = '/data/system/privacy_app_filter_target.txt';

let allApps = [];
let selectedPackages = new Set();

// Initialize
document.addEventListener('DOMContentLoaded', async function() {
    console.log('[Init] Privacy App Filter WebUI v1.4.0');
    
    await loadConfiguration();
    await loadAppList();
    
    // Show guide
    const guide = document.getElementById('configGuide');
    if (guide) guide.style.display = 'block';
});

// Load existing configuration from target.txt
async function loadConfiguration() {
    try {
        const result = await exec(`cat ${TARGET_FILE} 2>/dev/null`);
        if (result.errno === 0 && result.stdout) {
            const packages = result.stdout.split('\n')
                .map(line => line.trim())
                .filter(line => line && !line.startsWith('#'));
            selectedPackages = new Set(packages);
            console.log(`[Config] Loaded ${selectedPackages.size} packages`);
        }
    } catch (e) {
        console.warn('[Config] No existing configuration');
    }
}

// Load app list using kernelsu-alt
async function loadAppList() {
    const container = document.getElementById('appList');
    if (!container) return;
    
    container.innerHTML = '<p class="loading"><span class="spinner"></span> Loading apps...</p>';
    console.log('[Apps] Loading app list using kernelsu-alt...');
    
    try {
        // Use kernelsu-alt API - handles all version differences automatically
        const packages = await listPackages('user').catch(() => []);
        
        console.log(`[Apps] Found ${packages.length} packages`);
        
        if (packages.length === 0) {
            throw new Error('No packages found');
        }
        
        // Get package info for better display names
        let appEntries = [];
        try {
            const infos = await getPackagesInfo(packages);
            appEntries = packages.map((pkg, index) => ({
                name: infos[index]?.appLabel || formatPackageName(pkg),
                package: pkg
            }));
        } catch (e) {
            console.warn('[Apps] getPackagesInfo failed, using package names');
            appEntries = packages.map(pkg => ({
                name: formatPackageName(pkg),
                package: pkg
            }));
        }
        
        allApps = appEntries.sort((a, b) => a.package.localeCompare(b.package));
        console.log(`[Apps] ✓ Loaded ${allApps.length} apps`);
        renderAppList(allApps);
        
    } catch (e) {
        console.error('[Apps] Error:', e);
        showError(`Failed to load apps: ${e.message}`);
    }
}

// Format package name to display name
function formatPackageName(pkg) {
    const parts = pkg.split('.');
    let name = parts[parts.length - 1];
    return name.charAt(0).toUpperCase() + name.slice(1);
}

// Render app list to UI
function renderAppList(apps) {
    const container = document.getElementById('appList');
    if (!container) return;
    
    console.log(`[Render] Rendering ${apps.length} apps`);
    
    const html = apps.map(app => `
        <div class="app-item">
            <input type="checkbox" 
                id="check-${app.package.replace(/\./g, '_')}" 
                ${selectedPackages.has(app.package) ? 'checked' : ''} 
                data-package="${app.package}">
            <label for="check-${app.package.replace(/\./g, '_')}" class="app-info">
                <span class="app-label">${app.name}</span>
                <span class="app-package">${app.package}</span>
            </label>
        </div>
    `).join('');
    
    container.innerHTML = html;
    
    // Add event listeners
    container.querySelectorAll('input[type="checkbox"]').forEach(checkbox => {
        checkbox.addEventListener('change', function() {
            const pkg = this.dataset.package;
            if (this.checked) {
                selectedPackages.add(pkg);
            } else {
                selectedPackages.delete(pkg);
            }
        });
    });
}

// Show error message
function showError(message) {
    const container = document.getElementById('appList');
    if (container) {
        container.innerHTML = `<p class="loading">❌ ${message}</p>`;
    }
}

// Filter apps based on search
window.filterApps = function() {
    const query = document.getElementById('appSearch').value.toLowerCase();
    const filtered = allApps.filter(app => 
        app.package.toLowerCase().includes(query) || 
        app.name.toLowerCase().includes(query)
    );
    renderAppList(filtered);
};

// Show toast notification
function showToast(message, type = 'success') {
    // Remove existing toasts
    const existingToasts = document.querySelectorAll('.toast');
    existingToasts.forEach(toast => toast.remove());
    
    const toast = document.createElement('div');
    toast.className = `toast toast-${type}`;
    toast.textContent = message;
    
    document.body.appendChild(toast);
    
    // Trigger animation
    setTimeout(() => toast.classList.add('show'), 10);
    
    // Auto-remove after 4 seconds
    setTimeout(() => {
        toast.classList.remove('show');
        setTimeout(() => toast.remove(), 300);
    }, 4000);
}

// Save configuration
window.saveConfiguration = async function() {
    const btn = document.getElementById('saveConfigBtn');
    btn.disabled = true;
    btn.innerHTML = '<span class="spinner"></span> Saving...';
    
    try {
        const targetListStr = Array.from(selectedPackages).join('\n');
        const saveCmd = selectedPackages.size === 0 
            ? `echo -n '' > ${TARGET_FILE}`
            : `echo '${targetListStr.replace(/'/g, "'\\''")}' > ${TARGET_FILE}`;
        
        const result = await exec(saveCmd);
        
        if (result.errno === 0) {
            await exec(`chmod 644 ${TARGET_FILE}`);
            showToast(`✅ Configuration saved! ${selectedPackages.size} apps selected. Reboot to apply changes.`, 'success');
        } else {
            throw new Error('Failed to write target file');
        }
    } catch (e) {
        showToast(`❌ Failed to save: ${e.message}`, 'error');
        console.error('[Save] Error:', e);
    } finally {
        btn.disabled = false;
        btn.innerHTML = '💾 Save Configuration';
    }
};

// Toggle guide
window.toggleGuide = function() {
    const guide = document.getElementById('configGuide');
    const toggle = document.getElementById('guideToggle');
    if (guide.querySelector('.guide-content').style.display === 'none') {
        guide.querySelector('.guide-content').style.display = 'block';
        toggle.textContent = '↓';
    } else {
        guide.querySelector('.guide-content').style.display = 'none';
        toggle.textContent = '→';
    }
};
