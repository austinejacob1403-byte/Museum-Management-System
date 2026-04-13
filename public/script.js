document.addEventListener('DOMContentLoaded', () => {
    const API_URL = 'http://localhost:3000/api';
    
    let currentTable = null;
    let currentSchema = [];
    let primaryKeyField = null;

    const sidebarLinks = document.getElementById('sidebar-links');
    const welcomeView = document.getElementById('welcome-view');
    const tableView = document.getElementById('table-view');
    const tableTitle = document.getElementById('current-table-title');
    const btnAddRecord = document.getElementById('btn-add-record');
    
    const tableHead = document.getElementById('dynamic-table-head');
    const tableBody = document.getElementById('dynamic-table-body');

    // Modal elements
    const modal = document.getElementById('record-modal');
    const btnCloseModal = document.getElementById('btn-close-modal');
    const formFieldsContainer = document.getElementById('form-fields-container');
    const recordForm = document.getElementById('record-form');

    // 1. Initialize DB Explorer
    const loadTables = async () => {
        try {
            const res = await fetch(`${API_URL}/tables`);
            const json = await res.json();
            
            sidebarLinks.innerHTML = '';
            json.data.forEach(tableName => {
                const li = document.createElement('li');
                const a = document.createElement('a');
                a.href = '#';
                a.innerText = tableName;
                a.setAttribute('data-table', tableName);
                a.addEventListener('click', (e) => {
                    e.preventDefault();
                    // Update active state
                    document.querySelectorAll('.nav-links a').forEach(el => el.classList.remove('active'));
                    a.classList.add('active');
                    loadTableData(tableName);
                });
                li.appendChild(a);
                sidebarLinks.appendChild(li);
            });
        } catch (e) {
            console.error('Failed to load tables', e);
        }
    };

    // 2. Load Specific Table Data
    const loadTableData = async (tableName) => {
        currentTable = tableName;
        tableTitle.innerText = tableName;
        welcomeView.style.display = 'none';
        tableView.style.display = 'block';
        btnAddRecord.style.display = 'block';
        
        try {
            // Fetch Schema
            const schemaRes = await fetch(`${API_URL}/tables/${tableName}/schema`);
            const schemaJson = await schemaRes.json();
            currentSchema = schemaJson.data;
            
            // Find Primary Key
            const pkCol = currentSchema.find(col => col.pk === 1);
            primaryKeyField = pkCol ? pkCol.name : null;

            // Fetch Data
            const dataRes = await fetch(`${API_URL}/tables/${tableName}`);
            const dataJson = await dataRes.json();
            
            renderTable(dataJson.data);
            
        } catch (e) {
            console.error('Failed to load table data', e);
        }
    };

    // 3. Render Table HTML
    const renderTable = (rows) => {
        tableHead.innerHTML = '';
        tableBody.innerHTML = '';

        if(currentSchema.length === 0) return;

        // Headers
        currentSchema.forEach(col => {
            const th = document.createElement('th');
            th.innerText = col.name;
            tableHead.appendChild(th);
        });
        const thActions = document.createElement('th');
        thActions.innerText = 'Actions';
        tableHead.appendChild(thActions);

        // Body
        if(rows.length === 0) {
            const tr = document.createElement('tr');
            tr.innerHTML = `<td colspan="${currentSchema.length + 1}" style="text-align: center;">No records found.</td>`;
            tableBody.appendChild(tr);
            return;
        }

        rows.forEach(row => {
            const tr = document.createElement('tr');
            
            currentSchema.forEach(col => {
                const td = document.createElement('td');
                td.innerText = row[col.name] !== null ? row[col.name] : '';
                tr.appendChild(td);
            });

            // Action Delete button
            const tdActions = document.createElement('td');
            const delBtn = document.createElement('button');
            delBtn.className = 'btn-danger';
            delBtn.innerText = 'Delete';
            delBtn.onclick = () => deleteRecord(row);
            tdActions.appendChild(delBtn);
            
            tr.appendChild(tdActions);
            tableBody.appendChild(tr);
        });
    };

    // 4. Delete Record Logic
    const deleteRecord = async (row) => {
        if(!primaryKeyField) {
            alert('Cannot delete: No primary key detected securely for this table.');
            return;
        }

        const idValue = row[primaryKeyField];
        if(!confirm(`Are you sure you want to delete record where ${primaryKeyField} = ${idValue}?`)) return;

        try {
            const res = await fetch(`${API_URL}/tables/${currentTable}/${primaryKeyField}/${idValue}`, {
                method: 'DELETE'
            });
            const json = await res.json();
            if(json.success) {
                loadTableData(currentTable); // Refresh
            } else {
                alert('Error deleting: ' + json.error);
            }
        } catch (e) {
            console.error(e);
            alert('Failed to delete.');
        }
    };

    // 5. Open Add Record Modal
    btnAddRecord.addEventListener('click', () => {
        if(!currentSchema || currentSchema.length === 0) return;

        formFieldsContainer.innerHTML = '';
        currentSchema.forEach(col => {
            const div = document.createElement('div');
            div.className = 'form-group';
            div.innerHTML = `
                <label>${col.name} ${col.pk ? '(Primary Key)' : ''}</label>
                <input type="text" name="${col.name}" placeholder="Enter ${col.name}" ${col.pk ? 'required' : ''}>
            `;
            formFieldsContainer.appendChild(div);
        });

        // Use UUID generation logic similar to Java backend for ID fields 
        // if user wants to autofill, here we just let them type it.
        
        modal.style.display = 'flex';
    });

    // 6. Provide UI close triggers
    btnCloseModal.onclick = () => modal.style.display = 'none';
    window.onclick = (e) => {
        if(e.target === modal) modal.style.display = 'none';
    };

    // 7. Submit Add Record Form
    recordForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        
        const formData = new FormData(recordForm);
        const dataObj = {};
        formData.forEach((value, key) => {
            if(value.trim() !== "") {
                dataObj[key] = value.trim();
            }
        });

        try {
            const res = await fetch(`${API_URL}/tables/${currentTable}`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(dataObj)
            });
            const json = await res.json();
            
            if(json.success) {
                modal.style.display = 'none';
                recordForm.reset();
                loadTableData(currentTable); // Refresh
            } else {
                alert('Error adding record: ' + json.error);
            }
        } catch(err) {
            console.error(err);
            alert('Failed to add record.');
        }
    });

    // Boot
    loadTables();
});
