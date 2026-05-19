<%@ page language="java" contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Login</title>

    <style>
        body{
            font-family: Arial, sans-serif;
            background-color: #f2f2f2;
            display:flex;align-items:center;justify-content:center;
            margin: 100px auto;
        }
        .login-box {
            width: 400px;
            margin: 200px auto;
            padding: 20px;
            background: white;
            border-radius: 5px;
            box-shadow: 0 0 10px #aaa;
            height:400px;
        }
        input[type=text], input[type=password] {
            width: 90%;
            padding: 8px;
            margin-top: 5px;
        }
        input[type=submit] {
            width: 90%;
            padding: 8px;
            margin: 15px;
            background-color: #4CAF50;
            color: white;
            border: none;
            cursor: pointer;
        }
    </style>
</head>

<body>

<div class="login-box">
    <h2 align="center">Login</h2>

    <form action="<%=request.getContextPath()%>/login" method="post">

        <label>User Name</label><br><br>
        <input type="text" name="userName" autocomplete="off" required /><br><br>

        <label>Password</label><br><br>
        <input type="password" name="password" autocomplete="off" required /><br><br><br>

        <input type="submit"  /><br>
        <br>
        <%
                String error = (String)request.getAttribute("error");
                if (error != null) {
        %>
              <center>  <p style="color:red"><%= error %></p></center>
        <%
               }
        %>
    </form>
</div>

</body>
</html>
