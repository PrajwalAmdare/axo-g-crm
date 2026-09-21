const fs = require('fs');

const inputFile = 'D:/Infosai/POSTMAN/AXO-G CRM — Complete API Collection.postman_collection.json';
const outputFile = 'D:/Infosai/POSTMAN/AXO-G CRM - Structured API Collection.postman_collection.json';

let rawData = fs.readFileSync(inputFile, 'utf-8');
if (rawData.charCodeAt(0) === 0xFEFF) {
    rawData = rawData.slice(1);
}
const collection = JSON.parse(rawData);

const allRequests = [];

function flattenItems(items) {
    for (const item of items) {
        if (item.item) {
            flattenItems(item.item);
        } else if (item.request) {
            allRequests.push(item);
        }
    }
}

flattenItems(collection.item);

// We will organize them into these folders:
const structure = {
    "Authentication": [],
    "Admin - Leads": [],
    "Admin - Contractors": [],
    "Admin - Employees": [],
    "Admin - Misc": [],
    "Contractor App": [],
    "Public & Misc": []
};

allRequests.forEach(req => {
    // Get URL path
    let url = "";
    if (req.request.url && req.request.url.raw) {
        url = req.request.url.raw;
    } else if (req.request.url && typeof req.request.url === 'string') {
        url = req.request.url;
    }
    
    if (!url) {
        structure["Public & Misc"].push(req);
        return;
    }
    
    const urlLower = url.toLowerCase();
    
    if (urlLower.includes('/api/auth')) {
        structure["Authentication"].push(req);
    }
    else if (urlLower.includes('/api/admin/leads')) {
        structure["Admin - Leads"].push(req);
    }
    else if (urlLower.includes('/api/admin/contractors')) {
        structure["Admin - Contractors"].push(req);
    }
    else if (urlLower.includes('/api/admin/employees')) {
        structure["Admin - Employees"].push(req);
    }
    else if (urlLower.includes('/api/admin/')) {
        structure["Admin - Misc"].push(req);
    }
    else if (urlLower.includes('/api/contractor/')) {
        structure["Contractor App"].push(req);
    }
    else {
        structure["Public & Misc"].push(req);
    }
});

collection.item = [];

for (const [folderName, requests] of Object.entries(structure)) {
    if (requests.length > 0) {
        collection.item.push({
            name: folderName,
            item: requests
        });
    }
}

fs.writeFileSync(outputFile, JSON.stringify(collection, null, 2), 'utf-8');
console.log('Successfully written to', outputFile);
