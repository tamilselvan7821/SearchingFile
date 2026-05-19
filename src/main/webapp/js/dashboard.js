function showTab(tabId) {
    document.getElementById("raise").style.display = "none";
    document.getElementById("search").style.display = "none";

    document.getElementById(tabId).style.display = "block";

    document.getElementById("tabRaise").classList.remove("active");
    document.getElementById("tabSearch").classList.remove("active");

    document.getElementById("tab" + tabId.charAt(0).toUpperCase() + tabId.slice(1)).classList.add("active");
}

function raiseTicket() {
    const form = document.getElementById("uploadForm");
    const formData = new FormData(form);

    // DEBUG: see what is being sent
    for (let pair of formData.entries()) {
        console.log(pair[0], pair[1]);
    }

    const xhr = new XMLHttpRequest();
    xhr.open("POST", "upload", true);

    xhr.onload = function () {
        console.log("Status:", xhr.status);
        console.log("Response:", xhr.responseText);

        if (xhr.status === 200) {
            document.getElementById("output").innerText = xhr.responseText;
            form.reset();
        }
        else if(xhr.status === 401) {
            alert("Session expired. Please log in again.");
            window.location.href = "/SearchingFile-1.0-SNAPSHOT/index.jsp";
        }
         else {
            document.getElementById("output").innerText =
                "Error: " + xhr.status;
        }

    };

    xhr.onerror = function () {
        console.error("XHR network error");
    };

    xhr.send(formData);
}
function searchByTicketId() {
    const ticketId = document.getElementById("ticketId").value.trim();
    if (!ticketId) {
        alert("Enter Ticket ID");
        return;
    }
    fetch("search?type=ticketId&value=" + encodeURIComponent(ticketId), {
        headers: {
            "X-Fetch": "true" // let server know it's fetch/AJAX
        }
    })
    .then(res => {
        if (res.status === 401) {
            alert("Session expired. Please login again.");
            window.location.href = "/SearchingFile-1.0-SNAPSHOT/index.jsp";
            return;
        }
        if (!res.ok) throw new Error("HTTP error " + res.status);
        return res.json();
    })
    .then(data => {
        if (!data || !data.results) {
            document.getElementById("result").innerHTML = "No results";
            return;
        }
        // Build HTML from JSON
        let html = '';
        data.results.forEach(ticket => {
            html += `<div style="border:1px solid #ccc;padding:10px;margin-bottom:10px">`;
            html += `<b>Ticket ID:</b> ${ticket.ticketId}<br>`;
            html += `<b>Subject:</b> ${ticket.subject}<br>`;
            html += `<b>Description:</b> ${ticket.description}<br>`;
            if (ticket.files && ticket.files.length > 0) {
                html += `<b>Files :</b><ul>`;
                ticket.files.forEach(f => {
                    html += `<li> \uD83D\uDCC4 ${f.fileName} ` +
                            ` <a href="${f.viewUrl}">  \uD83D\uDC41 View</a> | ` +
                            ` <a href="${f.downloadUrl}"> ⬇ Download</a></li><br>`;
                });
                html += `</ul>`;
            }
            html += `</div>`;
        });
        document.getElementById("result").innerHTML = html;
    })
    .catch(err => console.error("Fetch error:", err));
}

function searchAnyType() {
    const anyType = document.getElementById("anyType").value.trim();
    if (!anyType) {
        alert("Enter search text");
        return;
    }
    fetch("search?type=any&value=" + encodeURIComponent(anyType), {
        headers: { "X-Fetch": "true" }
    })
    .then(res => {
        if (res.status === 401) {
            alert("Session expired. Please login again.");
            window.location.href = "/SearchingFile-1.0-SNAPSHOT/index.jsp";
            return;
        }
        if (!res.ok) throw new Error("HTTP error " + res.status);
        return res.json();
    })
    .then(data => {
        if (!data || !data.results) {
            document.getElementById("result").innerHTML = "No results";
            return;
        }
        let html = '';
        data.results.forEach(ticket => {
            html += `<div style="border:1px solid #ccc;padding:10px;margin-bottom:10px">`;
            html += `<b>Ticket ID:</b> ${ticket.ticketId}<br>`;
            html += `<b>Subject:</b> ${ticket.subject}<br>`;
            html += `<b>Description:</b> ${ticket.description}<br>`;
            if (ticket.files && ticket.files.length > 0) {
                html += `<b>Files :</b><ul>`;
                ticket.files.forEach(f => {
                    html += `<li> \uD83D\uDCC4 ${f.fileName} ` +
                            ` <a href="${f.viewUrl}">  \uD83D\uDC41 View</a> | ` +
                            ` <a href="${f.downloadUrl}"> ⬇ Download</a></li><br>`;
                });
                html += `</ul>`;
            }
            html += `</div>`;
        });
        document.getElementById("result").innerHTML = html;
    })
    .catch(err => console.error("Fetch error:", err));
}

function addUsers() {
    const userName = document.getElementById("username").value.trim();
    const userMail = document.getElementById("mail").value.trim();
    const pass = document.getElementById("password").value.trim();
    const error = document.getElementById("error");

    // validation
    if (userName === "" || userMail === "" || pass === "") {
        error.innerText = "Invalid details";
        return;
    }

    fetch("addUser", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            name:userName,
            passwordHash:pass,
            mail:userMail
        })
    })
    .then(res => res.text())
    .then(data => {
        error.innerText = data;
    })
    .catch(err => {
        error.innerText = "Error occurred";
        console.error(err);
    });
    document.getElementById("formId").reset();
}

