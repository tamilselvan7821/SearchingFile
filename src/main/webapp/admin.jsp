<%@ page language="java" contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>

<%
    String admin = (String) session.getAttribute("adminName");
    if (admin == null) {
        response.sendRedirect("index.jsp");
        return;
    }
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Admin Panel</title>

    <style>
        body {
            margin: 0;
            font-family: Arial, sans-serif;
            background-color: #f4f6f8;
        }

        /* HEADER */
        .header {
            background-color: #111827;
            color: white;
            padding: 15px 20px;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }

        .welcome {
            font-size: 18px;
        }

        .logout-btn {
            background-color: #ef4444;
            border: none;
            padding: 8px 15px;
            color: white;
            cursor: pointer;
            border-radius: 4px;
        }

        .logout-btn:hover {
            background-color: #dc2626;
        }

        /* TAB */
        .tabs {
            background-color: white;
            display: flex;
            border-bottom: 1px solid #ddd;
            margin: 10px;
        }

        .tab {
            padding: 25px 35px;
            font-weight: bold;
            color: #2563eb;
            border-bottom: 3px solid #2563eb;
        }

        /* CONTENT */
        .content {
            padding: 30px;
        }

        .card {
            background-color: white;
            padding: 20px;
            border-radius: 6px;
            box-shadow: 0 0 10px rgba(0,0,0,0.1);
            width: 500px;
        }

        input {
            width: 90%;
            padding: 8px;
            margin-top: 8px;
        }

        button {
            margin-top: 10px;
            padding: 10px;
            background-color: #2563eb;
            color: white;
            border: none;
            cursor: pointer;
            border-radius: 4px;
        }
    </style>
    <script src="<%=request.getContextPath()%>/js/dashboard.js"></script>

</head>

<body>

<!-- HEADER -->
<div class="header">
    <div class="welcome">
        Welcome  <b><%= admin %></b>
    </div>

    <form action="logout" method="post">
        <button class="logout-btn">Logout</button>
    </form>
</div>

<!-- TAB -->
<div class="tabs">
    <div class="tab">
        Add User
    </div>
</div>

<!-- CONTENT -->
<div class="content">

    <div class="card">
        <h3>Add New User</h3>

        <form id="formId">

            <label>Username</label>
            <input type="text" name="name" id="username" required /><br><br>

            <label>Password</label>
            <input type="password" name="passwordHash" id ="password" required /><br><br>

            <label>Mail</label>
            <input type="text" name="mail" id="mail" required /> <br><br>

            <button type="button" onclick="addUsers()"> Add User </button>
            <p id="error"> </p>

        </form>
    </div>

</div>

</body>
</html>
