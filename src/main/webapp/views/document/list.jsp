<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Documents" />
<%@ include file="../common/header.jsp" %>
<%@ include file="../common/navbar.jsp" %>

<!-- Preview Modal — UNCHANGED -->
<div class="modal fade" id="previewModal" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog modal-xl modal-dialog-centered">
        <div class="modal-content"
             style="border-radius:14px;overflow:hidden;border:none;
                    box-shadow:0 20px 60px rgba(0,0,0,0.3);">
            <div class="modal-header"
                 style="background:#0f172a;border:none;padding:14px 20px;">
                <div class="d-flex align-items-center gap-2">
                    <i class="bi bi-file-earmark-text text-white fs-5" id="previewIcon"></i>
                    <h6 class="modal-title mb-0 text-white fw-bold"
                        id="previewTitle">Document Preview</h6>
                    <span id="previewBadge"
                          class="badge bg-secondary ms-1"
                          style="font-size:11px;"></span>
                </div>
                <button type="button"
                        class="btn-close btn-close-white"
                        data-bs-dismiss="modal"></button>
            </div>
            <div id="previewBody"
                 style="background:#525659;min-height:78vh;position:relative;">
                <div id="previewLoading"
                     style="position:absolute;top:0;left:0;width:100%;height:100%;
                            display:flex;flex-direction:column;align-items:center;
                            justify-content:center;background:#525659;z-index:5;">
                    <div class="spinner-border text-light"
                         style="width:36px;height:36px;" role="status"></div>
                    <p style="color:#ccc;margin-top:14px;font-size:14px;">
                        Loading document...
                    </p>
                </div>
                <div id="pdfContainer"
                     style="display:none;overflow-y:auto;height:78vh;
                            background:#525659;padding:20px;"></div>
                <div id="codeContainer"
                     style="display:none;overflow:auto;height:78vh;
                            background:#1e1e1e;padding:0;"></div>
                <div id="imageContainer"
                     style="display:none;overflow:auto;height:78vh;
                            background:#525659;padding:20px;
                            display:flex;align-items:center;justify-content:center;">
                    <img id="previewImage" style="max-width:100%;max-height:100%;object-fit:contain;">
                </div>
                <div id="htmlContainer"
                     style="display:none;overflow:auto;height:78vh;
                            background:#fff;padding:20px;"></div>
                <div id="previewUnsupported"
                     style="display:none;text-align:center;padding:80px 40px;background:#f8fafc;">
                    <i class="bi bi-file-earmark-richtext"
                       style="font-size:64px;color:#cbd5e1;"></i>
                    <h5 style="color:#0f172a;font-weight:700;margin:20px 0 8px;">
                        Preview not available
                    </h5>
                    <p style="color:#64748b;font-size:14px;max-width:360px;margin:0 auto;">
                        This file type cannot be previewed in the browser.
                        Download it to view the full content.
                    </p>
                </div>
            </div>
            <div class="modal-footer"
                 style="background:#f8fafc;border-top:1px solid #e2e8f0;padding:10px 20px;">
                <span style="font-size:12px;color:#94a3b8;margin-right:auto;">
                    <i class="bi bi-eye me-1"></i>
                    View only — no download available in preview
                </span>
                <button type="button"
                        class="btn btn-outline-secondary btn-sm"
                        data-bs-dismiss="modal">Close</button>
            </div>
        </div>
    </div>
</div>

<!-- Card styles only -->
<style>
.doc-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
    gap: 16px;
}
.doc-card {
    background: #fff;
    border: 1px solid #e2e8f0;
    border-radius: 12px;
    padding: 18px;
    display: flex;
    flex-direction: column;
    gap: 12px;
    position: relative;
    overflow: hidden;
    transition: transform 0.15s ease, box-shadow 0.15s ease, border-color 0.15s ease;
}
.doc-card::before {
    content: '';
    position: absolute;
    top: 0; left: 0; right: 0;
    height: 3px;
    background: linear-gradient(90deg, #3b82f6, #6366f1);
    opacity: 0;
    transition: opacity 0.15s;
}
.doc-card:hover {
    transform: translateY(-2px);
    box-shadow: 0 6px 24px rgba(0,0,0,0.09);
    border-color: #bfdbfe;
}
.doc-card:hover::before { opacity: 1; }

.doc-icon {
    width: 44px; height: 44px;
    border-radius: 10px;
    display: flex; align-items: center; justify-content: center;
    font-size: 20px; flex-shrink: 0;
}
.doc-title  { font-size: 14px; font-weight: 600; color: #0f172a; line-height: 1.35; word-break: break-word; }
.doc-fname  { font-size: 11px; color: #94a3b8; margin-top: 2px; word-break: break-all;
              display:-webkit-box; -webkit-line-clamp:1; -webkit-box-orient:vertical; overflow:hidden; }

.doc-meta   { display:flex; flex-wrap:wrap; gap:6px 12px; font-size:12px; color:#64748b;
              border-top:1px solid #f1f5f9; padding-top:10px; }
.doc-meta-i { display:flex; align-items:center; gap:4px; }

.doc-actions { display:flex; gap:6px; }
.doc-actions .btn { flex:1; font-size:12px; padding:5px 8px;
                    display:flex; align-items:center; justify-content:center; gap:4px; }
.doc-actions .btn-danger { flex: 0 0 auto; }

.search-bar {
    position: relative;
    margin-bottom: 20px;
}
.search-bar i {
    position: absolute; left: 12px; top: 50%;
    transform: translateY(-50%); color: #94a3b8; pointer-events: none;
}
.search-bar input {
    width: 100%; padding: 9px 14px 9px 36px;
    border: 1px solid #e2e8f0; border-radius: 10px;
    font-size: 13.5px; color: #0f172a; outline: none;
    transition: border-color 0.15s, box-shadow 0.15s;
}
.search-bar input:focus {
    border-color: #6366f1;
    box-shadow: 0 0 0 3px rgba(99,102,241,0.1);
}
.stat-row { display:flex; gap:12px; flex-wrap:wrap; margin-bottom:20px; }
.stat-chip {
    display:flex; align-items:center; gap:6px;
    background:#fff; border:1px solid #e2e8f0;
    border-radius:50px; padding:6px 14px;
    font-size:12.5px; color:#374151; font-weight:500;
}
</style>

<div class="main-content">
    <div class="topbar">
        <span class="topbar-title">
            <i class="bi bi-files me-2 text-primary"></i>Documents
        </span>
        <c:if test="${sessionScope.userRole == 'ADMIN' or sessionScope.userRole == 'MANAGER'}">
            <a href="${pageContext.request.contextPath}/docs/upload"
               class="btn btn-primary btn-sm">
                <i class="bi bi-cloud-upload me-1"></i>Upload
            </a>
        </c:if>
    </div>

    <div class="page-body">
        <c:if test="${not empty param.success}">
            <div class="alert alert-success alert-dismissible fade show">
                <i class="bi bi-check-circle me-2"></i>${param.success}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>
        <c:if test="${not empty param.error}">
            <div class="alert alert-danger alert-dismissible fade show">
                <i class="bi bi-exclamation-triangle me-2"></i>${param.error}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>

        <c:choose>
            <c:when test="${not empty documents}">

                <!-- Stats row -->
                <div class="stat-row">
                    <div class="stat-chip">
                        <i class="bi bi-files text-primary"></i>
                        <strong>${totalCount}</strong>&nbsp;document(s)
                    </div>
                    <div class="stat-chip">
                        <i class="bi bi-shield-check text-success"></i>
                        Access-controlled vault
                    </div>
                </div>

                <!-- Search -->
                <div class="search-bar">
                    <i class="bi bi-search"></i>
                    <input type="text" id="docSearch"
                           placeholder="Search by title, type or uploader…"
                           oninput="filterCards(this.value)">
                </div>

                <!-- Cards grid -->
                <div class="doc-grid" id="docGrid">
                    <c:forEach var="doc" items="${documents}">
                        <div class="doc-card"
                             data-title="${doc.title}"
                             data-type="${doc.fileExtension}"
                             data-uploader="${doc.uploadedByName}">

                            <!-- Top: icon + title -->
                            <div class="d-flex align-items-start gap-3">
                                <div class="doc-icon bg-primary bg-opacity-10">
                                    <i class="bi bi-file-earmark-text text-primary"></i>
                                </div>
                                <div style="flex:1;min-width:0;">
                                    <div class="doc-title">${doc.title}</div>
                                    <div class="doc-fname">${doc.fileName}</div>
                                </div>
                            </div>

                            <!-- Badges -->
                            <div class="d-flex gap-2 flex-wrap">
                                <span class="badge bg-light text-dark border"
                                      style="font-size:11px;">${doc.fileExtension}</span>
                                <span class="badge
                                    <c:choose>
                                        <c:when test="${doc.accessLevel == 'PUBLIC'}">bg-success</c:when>
                                        <c:when test="${doc.accessLevel == 'USER'}">bg-info</c:when>
                                        <c:when test="${doc.accessLevel == 'MANAGER'}">bg-warning text-dark</c:when>
                                        <c:otherwise>bg-danger</c:otherwise>
                                    </c:choose>"
                                    style="font-size:11px;">${doc.accessLevel}</span>
                            </div>

                            <!-- Meta -->
                            <div class="doc-meta">
                                <div class="doc-meta-i">
                                    <i class="bi bi-hdd text-primary"></i>
                                    ${doc.readableFileSize}
                                </div>
                                <div class="doc-meta-i">
                                    <i class="bi bi-person text-secondary"></i>
                                    ${doc.uploadedByName}
                                </div>
                                <div class="doc-meta-i" style="width:100%;">
                                    <i class="bi bi-clock text-secondary"></i>
                                    ${doc.uploadedAt}
                                </div>
                            </div>

                            <!-- Actions — same logic as original, just restyled -->
                            <div class="doc-actions">
                                <button type="button"
                                        class="btn btn-sm btn-outline-primary"
                                        title="Preview"
                                        onclick="openPreview(${doc.id}, '${doc.title}', '${doc.fileExtension}')">
                                    <i class="bi bi-eye"></i> Preview
                                </button>

                                <c:if test="${sessionScope.userRole == 'ADMIN' or sessionScope.loggedInUser.hasPermission('DOWNLOAD_DOCUMENT')}">
                                    <a href="${pageContext.request.contextPath}/docs/download?id=${doc.id}"
                                       class="btn btn-sm btn-outline-success"
                                       title="Download">
                                        <i class="bi bi-download"></i> Download
                                    </a>
                                </c:if>

                                <c:if test="${sessionScope.userRole == 'ADMIN' or sessionScope.loggedInUser.hasPermission('DELETE_DOCUMENT')}">
                                    <form method="post"
                                          action="${pageContext.request.contextPath}/docs/list"
                                          style="display:contents;"
                                          onsubmit="return confirm('Delete this document? This cannot be undone.');">
                                        <input type="hidden" name="action" value="delete">
                                        <input type="hidden" name="docId" value="${doc.id}">
                                        <button type="submit"
                                                class="btn btn-sm btn-outline-danger"
                                                title="Delete">
                                            <i class="bi bi-trash"></i>
                                        </button>
                                    </form>
                                </c:if>
                            </div>

                        </div>
                    </c:forEach>
                </div>

                <!-- No results after search -->
                <div id="noSearchResults" style="display:none;text-align:center;padding:48px 24px;">
                    <i class="bi bi-search" style="font-size:40px;color:#cbd5e1;"></i>
                    <p class="mt-3 text-muted">No documents match your search.</p>
                </div>

            </c:when>
            <c:otherwise>
                <div class="text-center py-5">
                    <i class="bi bi-folder2-open" style="font-size:48px;color:#cbd5e1;"></i>
                    <p class="mt-3 text-muted">No documents available.</p>
                    <c:if test="${sessionScope.userRole == 'ADMIN' or sessionScope.userRole == 'MANAGER'}">
                        <a href="${pageContext.request.contextPath}/docs/upload"
                           class="btn btn-primary btn-sm">
                            Upload first document
                        </a>
                    </c:if>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<!-- External Libraries — UNCHANGED -->
<script src="https://cdn.jsdelivr.net/npm/pdfjs-dist@3.11.174/build/pdf.min.js"></script>
<link rel="stylesheet" href="https://cdn.jsdelivr.net/gh/highlightjs/cdn-release@11.8.0/build/styles/atom-one-dark.min.css">
<script src="https://cdn.jsdelivr.net/gh/highlightjs/cdn-release@11.8.0/build/highlight.min.js"></script>
<script src="https://cdnjs.cloudflare.com/ajax/libs/jszip/3.10.1/jszip.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/mammoth@1.6.0/mammoth.browser.min.js"></script>
<script>
var contextPath = '${pageContext.request.contextPath}';
var pdfDoc = null;

pdfjsLib.GlobalWorkerOptions.workerSrc =
    'https://cdn.jsdelivr.net/npm/pdfjs-dist@3.11.174/build/pdf.worker.min.js';

// Card search filter (new — only touches display)
function filterCards(q) {
    q = q.toLowerCase().trim();
    var visible = 0;
    document.querySelectorAll('.doc-card').forEach(function(card) {
        var hit = !q
            || (card.dataset.title    || '').toLowerCase().includes(q)
            || (card.dataset.type     || '').toLowerCase().includes(q)
            || (card.dataset.uploader || '').toLowerCase().includes(q);
        card.style.display = hit ? '' : 'none';
        if (hit) visible++;
    });
    var noRes = document.getElementById('noSearchResults');
    if (noRes) noRes.style.display = (visible === 0 && q) ? 'block' : 'none';
}

// ── Everything below is IDENTICAL to original ──────────────────

const FILE_TYPES = {
    'PDF': { category: 'pdf', icon: 'bi-file-pdf', color: '#dc2626' },
    'DOCX': { category: 'docx', icon: 'bi-file-word', color: '#2563eb' },
    'DOC': { category: 'docx', icon: 'bi-file-word', color: '#2563eb' },
    'PPTX': { category: 'pptx', icon: 'bi-file-slides', color: '#dc2626' },
    'PPT': { category: 'pptx', icon: 'bi-file-slides', color: '#dc2626' },
    'TXT': { category: 'text', icon: 'bi-file-text', color: '#6b7280' },
    'JSON': { category: 'code', icon: 'bi-file-code', color: '#f59e0b' },
    'PY': { category: 'code', icon: 'bi-file-code', color: '#3b82f6' },
    'JAVA': { category: 'code', icon: 'bi-file-code', color: '#f97316' },
    'JS': { category: 'code', icon: 'bi-file-code', color: '#fbbf24' },
    'TS': { category: 'code', icon: 'bi-file-code', color: '#3b82f6' },
    'HTML': { category: 'code', icon: 'bi-file-code', color: '#ff6b6b' },
    'CSS': { category: 'code', icon: 'bi-file-code', color: '#3b82f6' },
    'SQL': { category: 'code', icon: 'bi-file-code', color: '#14b8a6' },
    'XML': { category: 'code', icon: 'bi-file-code', color: '#a78bfa' },
    'CPP': { category: 'code', icon: 'bi-file-code', color: '#0ea5e9' },
    'C': { category: 'code', icon: 'bi-file-code', color: '#0ea5e9' },
    'RUBY': { category: 'code', icon: 'bi-file-code', color: '#ef4444' },
    'GO': { category: 'code', icon: 'bi-file-code', color: '#0ea5e9' },
    'PHP': { category: 'code', icon: 'bi-file-code', color: '#9333ea' },
    'JSX': { category: 'code', icon: 'bi-file-code', color: '#06b6d4' },
    'TSX': { category: 'code', icon: 'bi-file-code', color: '#3b82f6' },
    'SCSS': { category: 'code', icon: 'bi-file-code', color: '#c81e1e' },
    'YAML': { category: 'code', icon: 'bi-file-code', color: '#dc2626' },
    'YML': { category: 'code', icon: 'bi-file-code', color: '#dc2626' },
    'BASH': { category: 'code', icon: 'bi-file-code', color: '#000000' },
    'SH': { category: 'code', icon: 'bi-file-code', color: '#000000' },
    'GRADLE': { category: 'code', icon: 'bi-file-code', color: '#02303a' },
    'MAVEN': { category: 'code', icon: 'bi-file-code', color: '#c41e3a' },
    'GIT': { category: 'code', icon: 'bi-file-code', color: '#f1502f' },
    'JPG': { category: 'image', icon: 'bi-image', color: '#10b981' },
    'JPEG': { category: 'image', icon: 'bi-image', color: '#10b981' },
    'PNG': { category: 'image', icon: 'bi-image', color: '#10b981' },
    'GIF': { category: 'image', icon: 'bi-image', color: '#10b981' },
    'WEBP': { category: 'image', icon: 'bi-image', color: '#10b981' },
    'SVG': { category: 'code', icon: 'bi-file-code', color: '#ff9a00' }
};

function openPreview(docId, title, fileExt) {
    const ext = fileExt.toUpperCase();
    const typeInfo = FILE_TYPES[ext] || { category: 'unsupported', icon: 'bi-file', color: '#6b7280' };

    document.getElementById('previewTitle').textContent = title;
    document.getElementById('previewBadge').textContent = ext;
    document.getElementById('previewIcon').className = 'bi ' + typeInfo.icon + ' text-white fs-5';

    document.getElementById('previewLoading').style.display = 'flex';
    document.getElementById('pdfContainer').style.display = 'none';
    document.getElementById('codeContainer').style.display = 'none';
    document.getElementById('imageContainer').style.display = 'none';
    document.getElementById('htmlContainer').style.display = 'none';
    document.getElementById('previewUnsupported').style.display = 'none';

    document.getElementById('pdfContainer').innerHTML = '';
    document.getElementById('codeContainer').innerHTML = '';
    document.getElementById('htmlContainer').innerHTML = '';

    new bootstrap.Modal(document.getElementById('previewModal')).show();

    const category = typeInfo.category;
    switch(category) {
        case 'pdf':   loadPdf(docId);       break;
        case 'text':  loadText(docId);      break;
        case 'code':  loadCode(docId, ext); break;
        case 'image': loadImage(docId, ext);break;
        case 'docx':  loadDocx(docId);      break;
        case 'pptx':  loadPptx(docId);      break;
        default:      showUnsupported();
    }
}

function loadPdf(docId) {
    var url = contextPath + '/docs/preview?id=' + docId;
    pdfjsLib.getDocument(url).promise.then(function(pdf) {
        pdfDoc = pdf;
        var container = document.getElementById('pdfContainer');
        container.innerHTML = '';
        var renderPromises = [];
        for (var i = 1; i <= pdf.numPages; i++) {
            renderPromises.push(renderPage(pdf, i, container));
        }
        Promise.all(renderPromises).then(function() {
            document.getElementById('previewLoading').style.display = 'none';
            container.style.display = 'block';
        });
    }).catch(function(err) {
        showError('Could not load PDF', 'The file may be corrupted or inaccessible.');
        console.error('PDF load error:', err);
    });
}

function renderPage(pdf, pageNum, container) {
    return pdf.getPage(pageNum).then(function(page) {
        var scale = 1.4;
        var viewport = page.getViewport({ scale: scale });
        var pageWrapper = document.createElement('div');
        pageWrapper.style.cssText =
            'margin:0 auto 16px;box-shadow:0 2px 8px rgba(0,0,0,0.4);' +
            'width:fit-content;background:#fff;';
        var canvas = document.createElement('canvas');
        var ctx = canvas.getContext('2d');
        canvas.height = viewport.height;
        canvas.width = viewport.width;
        pageWrapper.appendChild(canvas);
        container.appendChild(pageWrapper);
        return page.render({ canvasContext: ctx, viewport: viewport }).promise;
    });
}

function loadText(docId) {
    fetch(contextPath + '/docs/preview?id=' + docId)
        .then(function(r) { return r.text(); })
        .then(function(text) {
            var container = document.getElementById('codeContainer');
            container.innerHTML =
                '<pre style="background:#1e1e1e;padding:24px;' +
                'font-size:13px;line-height:1.7;white-space:pre-wrap;' +
                'word-break:break-word;color:#e0e0e0;margin:0;' +
                'font-family:\'Courier New\', monospace;">' +
                escapeHtml(text) + '</pre>';
            document.getElementById('previewLoading').style.display = 'none';
            container.style.display = 'block';
        })
        .catch(function(err) {
            showError('Could not load text', 'The file may be corrupted or inaccessible.');
            console.error('Text load error:', err);
        });
}

function loadCode(docId, ext) {
    fetch(contextPath + '/docs/preview?id=' + docId)
        .then(function(r) { return r.text(); })
        .then(function(code) {
            var container = document.getElementById('codeContainer');
            var languageMap = {
                'PY':'python','JAVA':'java','JS':'javascript','TS':'typescript',
                'HTML':'html','CSS':'css','SQL':'sql','XML':'xml','CPP':'cpp',
                'C':'c','RUBY':'ruby','GO':'go','PHP':'php','JSX':'jsx',
                'TSX':'typescript','SCSS':'scss','YAML':'yaml','YML':'yaml',
                'BASH':'bash','SH':'bash','JSON':'json','GRADLE':'gradle',
                'MAVEN':'xml','GIT':'txt'
            };
            var language = languageMap[ext] || 'plaintext';
            var codeElement = document.createElement('pre');
            var codeBlock = document.createElement('code');
            codeBlock.className = 'language-' + language;
            codeBlock.textContent = code;
            codeElement.appendChild(codeBlock);
            codeElement.style.cssText = 'margin:0;border-radius:0;background:#1e1e1e;';
            container.appendChild(codeElement);
            hljs.highlightElement(codeBlock);
            document.getElementById('previewLoading').style.display = 'none';
            container.style.display = 'block';
        })
        .catch(function(err) {
            showError('Could not load code', 'The file may be corrupted or inaccessible.');
            console.error('Code load error:', err);
        });
}

function loadImage(docId, ext) {
    var url = contextPath + '/docs/preview?id=' + docId;
    var img = document.getElementById('previewImage');
    img.onload = function() {
        document.getElementById('previewLoading').style.display = 'none';
        document.getElementById('imageContainer').style.display = 'flex';
    };
    img.onerror = function() {
        showError('Could not load image', 'The file may be corrupted or inaccessible.');
    };
    img.src = url;
}

function loadDocx(docId) {
    fetch(contextPath + '/docs/preview?id=' + docId)
        .then(function(response) {
            if (!response.ok) throw new Error('HTTP ' + response.status);
            return response.arrayBuffer();
        })
        .then(function(arrayBuffer) {
            mammoth.convertToHtml({ arrayBuffer: arrayBuffer })
                .then(function(result) {
                    var container = document.getElementById('htmlContainer');
                    container.innerHTML =
                        '<div style="padding:32px 40px;background:#fff;' +
                        'font-family:Calibri,sans-serif;font-size:14px;' +
                        'line-height:1.7;color:#1a1a1a;max-width:800px;margin:0 auto;">'
                        + result.value +
                        '</div>';
                    document.getElementById('previewLoading').style.display = 'none';
                    container.style.display = 'block';
                })
                .catch(function(err) {
                    showError('Could not load DOCX', 'The file may be corrupted or inaccessible.');
                    console.error('Mammoth error:', err);
                });
        })
        .catch(function(err) {
            showError('Could not load DOCX', 'Server could not find the file. Try re-uploading.');
            console.error('DOCX fetch error:', err);
        });
}

function loadPptx(docId) {
    fetch(contextPath + '/docs/preview?id=' + docId)
        .then(function(response) {
            if (!response.ok) throw new Error('HTTP ' + response.status);
            return response.arrayBuffer();
        })
        .then(function(arrayBuffer) {
            JSZip.loadAsync(arrayBuffer)
                .then(function(zip) {
                    var slideFiles = [];
                    zip.forEach(function(path, file) {
                        if (path.match(/^ppt\/slides\/slide[0-9]+\.xml$/)) {
                            slideFiles.push({ path: path, file: file });
                        }
                    });

                    slideFiles.sort(function(a, b) {
                        var na = parseInt(a.path.replace(/\D/g, ''));
                        var nb = parseInt(b.path.replace(/\D/g, ''));
                        return na - nb;
                    });

                    var promises = slideFiles.map(function(s) {
                        return s.file.async('text');
                    });

                    return Promise.all(promises);
                })
                .then(function(slideTexts) {
                    var container = document.getElementById('htmlContainer');
                    var html = '<div style="background:#f1f5f9;padding:24px;">';

                    slideTexts.forEach(function(xml, i) {
                        var parser = new DOMParser();
                        var doc = parser.parseFromString(xml, 'text/xml');
                        var textNodes = doc.getElementsByTagName('a:t');

                        var lines = [];
                        for (var t = 0; t < textNodes.length; t++) {
                            var txt = textNodes[t].textContent.trim();
                            if (txt) lines.push(txt);
                        }

                        html += '<div style="background:#fff;border-radius:10px;' +
                                'margin-bottom:20px;padding:28px 32px;' +
                                'box-shadow:0 1px 4px rgba(0,0,0,0.1);">';
                        html += '<div style="font-size:11px;font-weight:700;' +
                                'color:#94a3b8;letter-spacing:0.08em;' +
                                'text-transform:uppercase;margin-bottom:14px;">' +
                                'Slide ' + (i + 1) + '</div>';

                        if (lines.length === 0) {
                            html += '<p style="color:#94a3b8;font-style:italic;' +
                                    'font-size:13px;">No text content on this slide</p>';
                        } else {
                            // First line treated as title
                            html += '<div style="font-size:20px;font-weight:700;' +
                                    'color:#0f172a;margin-bottom:12px;' +
                                    'border-bottom:2px solid #e2e8f0;padding-bottom:10px;">' +
                                    escapeHtml(lines[0]) + '</div>';
                            for (var j = 1; j < lines.length; j++) {
                                html += '<div style="font-size:14px;color:#374151;' +
                                        'padding:4px 0 4px 12px;' +
                                        'border-left:3px solid #e2e8f0;margin-bottom:6px;">' +
                                        escapeHtml(lines[j]) + '</div>';
                            }
                        }
                        html += '</div>';
                    });

                    html += '</div>';
                    container.innerHTML = html;
                    document.getElementById('previewLoading').style.display = 'none';
                    container.style.display = 'block';
                })
                .catch(function(err) {
                    showError('Could not load PPTX',
                        'File may be corrupted. Try re-uploading.');
                    console.error('PPTX parse error:', err);
                });
        })
        .catch(function(err) {
            showError('Could not load PPTX',
                'Server could not find the file. Try re-uploading.');
            console.error('PPTX fetch error:', err);
        });
}

function escapeHtml(text) {
    return text
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;');
}

function showUnsupported() {
    setTimeout(function() {
        document.getElementById('previewLoading').style.display = 'none';
        document.getElementById('previewUnsupported').style.display = 'flex';
    }, 400);
}

function showError(title, message) {
    document.getElementById('previewLoading').style.display = 'none';
    document.getElementById('previewUnsupported').style.display = 'flex';
    document.getElementById('previewUnsupported').querySelector('h5').textContent = title;
    document.getElementById('previewUnsupported').querySelector('p').textContent = message;
}

document.getElementById('previewModal').addEventListener('hidden.bs.modal', function() {
    document.getElementById('pdfContainer').innerHTML = '';
    document.getElementById('pdfContainer').style.display = 'none';
    document.getElementById('codeContainer').innerHTML = '';
    document.getElementById('codeContainer').style.display = 'none';
    document.getElementById('htmlContainer').innerHTML = '';
    document.getElementById('htmlContainer').style.display = 'none';
    document.getElementById('imageContainer').style.display = 'none';
    document.getElementById('previewUnsupported').style.display = 'none';
    document.getElementById('previewLoading').style.display = 'flex';
    pdfDoc = null;
});
</script>

<%@ include file="../common/footer.jsp" %>