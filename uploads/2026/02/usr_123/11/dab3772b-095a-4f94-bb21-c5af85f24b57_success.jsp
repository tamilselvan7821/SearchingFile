<%@ page language="java" contentType="text/html; charset = UTF-8" pageEncoding = "UTF-8" errorPage="error.jsp" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<html>
    <head>
    </head>
    <body>
    <!--
    <h2>${student} </h2>
    <c:set var="lang" value="Java"/>
    <h2>${lang}</h2>
    <c:out value="zoho" />
    <c:import url="http://google.com"> </c:import>
    ${student}
    <c:forEach items="${student}" var="s">
        ${s.name} <br/>
    </c:forEach>

    <sql:setDataSource var="db" driver="com.mysql.cj.jdbc.Driver" url="jdbc:mysql://localhost:3306/users" user="root" password="Tamizh@7821" />
    <sql:query var="rs" dataSource="${db}">select * from signup</sql:query>

    <h1> users : ${users}</h1>
    <c:forEach items="${users}" var="pr">
        <c:out value="${pr.name} - ${fn:length(pr.name)}"/> <c:out value="${pr.password} -  ${fn:length(pr.password)}"/>
    </c:forEach>

    <c:set var="name" value="apple orange mango lemon" />
    <c:forEach items="${fn:split(name, 'a')}" var="val" >
            <br>
            ${val}
    </c:forEach>
    ${fn:indexOf(name, "man")}
    contains :  ${fn:contains(name, "mango")}
           <c:if test="${fn:contains(name, 'll')}" >
                 apple is there...
           </c:if>
            <c:if test="${fn:endsWith(name,'lemon')}" >
               <h1>  ends with lemon </h1>
           </c:if>
            ${fn:toUpperCase(name)}
    -->

    <h1>hello world india tami nadu</h1>
    <c:set var="name" value="apple orange mango lemon" />
        <c:if test="${fn:toUpperCase(name)}" >
          <h1>  ends with lemon </h1>
       </c:if>
    ${fn:toUpperCase(name)}
    </body>
</html>