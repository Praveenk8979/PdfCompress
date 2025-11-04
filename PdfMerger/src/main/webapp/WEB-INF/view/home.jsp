<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<!-- @Author Govind Sharma
     Created on 16/10/24 -->

<html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Home Page</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-EVSTQN3/azprG1Anm3QDgpJLIm9Nao0Yz1ztcQTwFspd3yD65VohhpuuCOmLASjC" crossorigin="anonymous">
    <style>
        /* Set the size of the canvas element */
        #loader {
    display: none;
    border: 8px solid #f3f3f3;
    border-radius: 50%;
    border-top: 8px solid #3498db;
    width: 80px;
    height: 80px;
    animation: spin 1s linear infinite;
    position: fixed;
    top: 41%;
    left: 47%;
    transform: translate(-50%, -50%);
    background-color:rgba(250,250,250,0.8);
    
}

/* Animation for the loader */
@keyframes spin {
    0% { transform: rotate(0deg); }
    100% { transform: rotate(360deg); }
}

    </style>
</head>
<body id="loader-overlay">
    <div class="container mt-5">
        <div class="card">
            <div class="card-header">
            <div class="row m-2">
	        <div class="col-lg-1 col-md-4 col-12 d-none d-md-block">
		    <img
			src="${pageContext.request.contextPath}/staticResources/images/logo4.png"
			alt="" height="80px" class="w-100">
	</div>
	 <div class="col-lg-10 col-md-6 col-10 text-center">
	     	<h2>Meerut Development Authority Document Software</h2>
	 </div>
</div>
                <center><h4>PDF Merger Application</h4></center>
            </div>
             <c:if test="${not empty message}">
            <div class="alert alert-warning text-center" role="alert">${message}</div>
            </c:if>
			<div class="card-body mt-5 mb-5">
			   <form class='conatiner' action='' id='dataform'>
			   <div class='row'>
                <div class="form-group col-6">
                    <label for="source">Source</label>
                    <input type="text" class="form-control" id="source" name="source" aria-describedby="emailHelp" placeholder="Enter L and R Pdf Source Path....">
                </div>
                <div class="form-group col-6">
                    <label for="destination">Destination</label>
                    <input type="text" class="form-control" id="destination" name="destination" placeholder="Enter Destination Where you want to save.....">
                </div>
                </div>
                <center><input value='Merge and Save' onclick='showLoader()' class='btn btn-success mt-5' readonly/></center>
		      </form>
			</div>
        </div>
        <span style='color:red;'>
         <br/>
            Note: &nbsp हमारे पास एक ही नाम के साथ दो पीडीएफ हैं, केवल एक प्रत्यय है जिसे एल और आर अक्षर द्वारा दाएं और बाएं के रूप में पीडीएफ की पहचान करने के लिए जोड़ा गया है।<br/>
            Note: &nbsp हम उस स्रोत का चयन कर सकते हैं जहां दोनों पीडीएफ सहेजे गए हैं और फिर वह गंतव्य प्रदान कर सकते हैं जहां आप दोनों पीडीएफ के संयोजन को सहेजना चाहते हैं।
        </span>
    </div>
      <div id="loader" class="loader"></div>
    <script>
    function showLoader() {
        if (document.getElementById('source').value === '' || document.getElementById('destination').value === '') {
            alert('Source or Destination cannot be empty. Please try again.');
        } else {
            document.getElementById("loader").style.display = "block";

            // Collect form data
            const formData = new FormData();
            formData.append('source', document.getElementById('source').value);
            formData.append('destination', document.getElementById('destination').value);

            // Send AJAX POST request
            fetch('<%= request.getContextPath() %>/merge', { // Change pageContext syntax
                method: 'POST',
                body: formData
            })
            .then(response => response.json()) // Parse as JSON
            .then(data => {
                // Hide the loader
                document.getElementById("loader").style.display = "none";
                
                // Process the response
                if (data.success) {
                    alert(data.message); // Successful merge
                } else {
                    alert("Merge and Save not successful: " + data.message);
                }
            })
            .catch(error => {
                // Hide the loader
                document.getElementById("loader").style.display = "none";
                console.error("Error:", error);
                alert("An error occurred.");
            });
        }
    }

       
        
    </script>

</body>
</html>
