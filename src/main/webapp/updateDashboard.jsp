<%@ page session="true" %>
<%
    if(session.getAttribute("userid") == null){
        response.sendRedirect("index.jsp");
        return;
    }
%>
<html>
<head>
    <title>update password</title>
    <style>
        body{
            font-family: Arial, sans-serif;
            background-color: #f2f2f2;
            display:flex;align-items:center;justify-content:center;
            margin: 100px auto;
        }
        .container {
            width: 400px;
            margin: 100px auto;
            padding: 20px;
            background: white;
            border-radius: 5px;
            box-shadow: 0 0 10px #aaa;
            height:400px;
        }
        input[type=password] {
            width: 90%;
            padding: 8px;
            margin-top: 5px;
        }
        button{
            width: 90%;
            padding: 8px;
            margin: 15px;
            background-color: #4CAF50;
            color: white;
            border: none;
            cursor: pointer;
        }
        h2{
            text-align : center;
            color : green;
        }
        .error{
            color:red;
            text-align : center;
        }
    </style>
</head>
<body>
    <div class="container">
        <h2>Update Password</h2>
        <form action="updatePassword" method="POST">
            <label>Current Password</label><br>
            <input type="password" name="currentPwd" required /><br><br>
            <label>New Password</label><br>
            <input type="password" name="newPwd" required /><br><br>
            <label>Confirm Password</label><br>
            <input type="password" name="confirmPwd" required /><br><br>
            <button type="submit">Update</button>
        </form>
        <% if(request.getAttribute("error") != null){ %>
        <p class="error"><%= request.getAttribute("error") %> </p>
        <% } %>
    </div>
</body>
</html>