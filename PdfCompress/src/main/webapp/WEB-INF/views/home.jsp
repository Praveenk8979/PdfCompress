<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>PDF Compressor</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
<div class="container mt-5">
    <div class="card">
        <div class="card-header text-center">
            <h3>PDF Compressor</h3>
        </div>
        <div class="card-body">
            <form id="compressForm">
                <div class="mb-3">
                    <label class="form-label">Source Directory</label>
                    <input type="text" class="form-control" id="source" name="source" required>
                </div>
                <button type="button" class="btn btn-primary w-100" onclick="submitForm()">Compress PDFs</button>
            </form>
        </div>
    </div>
    <div id="loader" class="mt-3" style="display:none;">Compressing...</div>
    <div class="alert mt-3 d-none" id="resultMessage"></div>
</div>

<script>
    function submitForm() {
        const source = document.getElementById('source').value.trim();
        const resultMessage = document.getElementById('resultMessage');

        if (!source) {
            alert("Please enter source directory!");
            return;
        }

        document.getElementById('loader').style.display = 'block';

        const formData = new FormData();
        formData.append('source', source);

        fetch('<%= request.getContextPath() %>/compress', {
            method: 'POST',
            body: formData
        })
            .then(response => response.json())
            .then(data => {
                document.getElementById('loader').style.display = 'none';
                resultMessage.className = 'alert mt-3 ' + (data.success ? 'alert-success' : 'alert-danger');
                resultMessage.textContent = data.message;
                resultMessage.classList.remove('d-none');
            })
            .catch(error => {
                document.getElementById('loader').style.display = 'none';
                resultMessage.className = 'alert mt-3 alert-danger';
                resultMessage.textContent = '❌ Error occurred while compressing.';
                resultMessage.classList.remove('d-none');
                console.error('Error:', error);
            });
    }
</script>
</body>
</html>
