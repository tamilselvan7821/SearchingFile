<%@ page language="java" contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>
<%
    String user = (String) session.getAttribute("userName");
    if (user == null) {
        response.sendRedirect("index.jsp");
        return;
    }
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Dashboard</title>

<style>

body{
    margin:0;
    font-family: Arial, sans-serif;
    background-color:#f4f6f8;
    lien-height:1.6;
}
html{
    scroll-behavior:smooth;
}
/* HEADER */

.header{
    background-color:#1f2937;
    color:white;
    padding:15px 20px;
    display:flex;
    justify-content:space-between;
    align-items:center;
}

.header .welcome{
    font-size:18px;
}

.logout-btn{
    background-color:#ef4444;
    border:none;
    padding:8px 15px;
    color:white;
    cursor:pointer;
    border-radius:4px;
}

.logout-btn:hover{
    background-color:#dc2626;
}

/* TABS */

.tabs{
    background-color:white;
    display:flex;
    border-bottom:1px solid #ddd;
    margin:10px;
}

.tab{
    padding:20px 30px;
    cursor:pointer;
    font-weight:bold;
    color:#333;
}

.tab:hover{
    background-color:#f0f0f0;
}

.tab.active{
    border-bottom:3px solid #2563eb;
    color:#2563eb;
}

/* CONTENT */

.content{
    padding:30px;
    display:flex;
    justify-content:center;
}

/* CARD */

.card{
    background-color:white;
    padding:25px;
    border-radius:8px;
    box-shadow:0 0 12px rgba(0,0,0,0.08);
    width:800px;
    max-width:95%;
}

/* FORM INPUTS */

input, textarea{
    width:100%;
    padding:10px;
    margin-top:6px;
    border-radius:5px;
    border:1px solid #ccc;
}
input[type="text"]{
    height:40px;
    font-size:16px;
}
textarea{
    resize:vertical;
}

/* BUTTON */

button{
    margin-top:10px;
    padding:10px 16px;
    background-color:#2563eb;
    color:white;
    border:none;
    cursor:pointer;
    border-radius:4px;
}

button:hover{
    background-color:#1d4ed8;
}

/* SEARCH LAYOUT */

.search-row{
    display:flex;
    gap:10px;
    margin-top:6px;
}

.search-row input{
    flex:1;
}

.search-row button{
    width:120px;
}

/* RESULT AREA */

#result{
    margin-top:20px;
}

/* TICKET RESULT CARD */

.ticket-result{
    background:white;
    border:1px solid #ddd;
    padding:15px;
    border-radius:6px;
    margin-bottom:15px;
}

.file-links a{
    display:block;
    color:#2563eb;
    text-decoration:none;
    margin-top:4px;
}

.file-links a:hover{
    text-decoration:underline;
}

</style>

    <script src="<%=request.getContextPath()%>/js/dashboard.js"></script>

</head>

<body>

<!-- HEADER -->
<div class="header">
    <div class="welcome">
        Welcome, <b><%= user %></b>
    </div>

    <form action="logout" method="post">
        <button class="logout-btn">Logout</button>
    </form>
</div>

<!-- TABS -->
<div class="tabs">
    <div class="tab active" id="tabRaise" onclick="showTab('raise')">
        Raise Ticket
    </div>
    <div class="tab" id="tabSearch" onclick="showTab('search')">
        Search Ticket
    </div>
</div>

<!-- CONTENT -->
<div class="content">

    <!-- Raise Ticket -->
<div id="raise" class="card">

    <h3>Raise Ticket</h3>

    <form id="uploadForm" enctype="multipart/form-data">

        <label>Subject</label><br>
        <input type="text" name="subject" id="subjectId" required />
        <br><br>

        <label>Description</label><br>
        <textarea name="description" id="descriptionId" rows="5" required></textarea>
        <br><br>

        <label>Upload Files</label><br>
        <input type="file" name="files" multiple />
        <br><br>

        <button type="button" onclick="raiseTicket()">Submit Ticket</button>

        <p id="output"></p>

    </form>

</div>


    <!-- Search Ticket -->
<div id="search" class="card" style="display:none;">

    <h3>Search Ticket</h3>

    <div class="search-section">

        <!-- Search by Ticket ID -->
        <div class="search-box">
            <label>Search by Ticket ID</label>
            <div class="search-row">
                <input type="text" id="ticketId" placeholder="Enter Ticket ID">
                <button type="button" onclick="searchByTicketId()">Search</button>
            </div>
        </div>

        <br><br>

        <!-- Global Search -->
        <div class="search-box">
            <label>Global Search</label>
            <div class="search-row">
                <input type="text" id="anyType" placeholder="Search subject, description, files...">
                <button type="button" onclick="searchAnyType()">Search</button>
            </div>
        </div>

    </div>

    <br>

    <!-- Result area -->
    <div id="result" class="result-box"></div>

</div>

</div>

</body>
</html>
