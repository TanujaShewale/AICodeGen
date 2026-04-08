// Global variables
let currentChatId = null;
let currentLanguage = 'Java';
let isLoading = false;

// DOM Elements
const chatMessages = document.getElementById('chatMessages');
const promptInput = document.getElementById('promptInput');
const languageSelect = document.getElementById('languageSelect');
const generateBtn = document.getElementById('generateBtn');
const newChatBtn = document.getElementById('newChatBtn');
const historyList = document.getElementById('historyList');
const darkModeToggle = document.getElementById('darkModeToggle');
const loadingModal = new bootstrap.Modal(document.getElementById('loadingModal'));

// Initialize
document.addEventListener('DOMContentLoaded', () => {
    loadChatHistory();
    setupEventListeners();
    checkDarkModePreference();
});

// Event Listeners
function setupEventListeners() {

    if(generateBtn)
        generateBtn.addEventListener('click', generateCode);

    if(newChatBtn)
        newChatBtn.addEventListener('click', startNewChat);

    if(darkModeToggle)
        darkModeToggle.addEventListener('change', toggleDarkMode);

    if(languageSelect)
        languageSelect.addEventListener('change', (e)=>{
            currentLanguage = e.target.value;
        });

    if(promptInput){
        promptInput.addEventListener('keypress',(e)=>{
            if(e.key === 'Enter' && !e.shiftKey){
                e.preventDefault();
                generateCode();
            }
        });
    }
}

async function generateCode(){

    const prompt = promptInput.value.trim();

    if(!prompt){
        showError("Please enter a coding problem");
        return;
    }

    if(isLoading) return;

    isLoading = true;
    showLoading();

    try{

        // 🔹 CHANGED URL
        const response = await fetch('generate',{
            method:'POST',
            headers:{
                'Content-Type':'application/json'
            },
            body:JSON.stringify({
                prompt:prompt,
                language:currentLanguage
            })
        });

        const data = await response.json();

        if(data.error) throw new Error(data.error);

        addUserMessage(prompt);
        addAIResponse(data);

        promptInput.value = "";
        currentChatId = data.id;

        loadChatHistory();

    }catch(error){

        console.error(error);
        showError("Failed to generate code");

    }finally{

        isLoading = false;
        hideLoading();

    }

}

// User Message
function addUserMessage(prompt){

    const div = document.createElement('div');
    div.className = "message user-message";

    div.innerHTML = `
        <div class="message-content">
            <strong>You</strong><br>
            ${escapeHtml(prompt)}
        </div>
    `;

    chatMessages.appendChild(div);
    scrollToBottom();
}

// AI Response
function addAIResponse(data){

    const div = document.createElement('div');
    div.className = "message ai-message";
    div.id = "message-"+data.id;

    div.innerHTML = `
    <div class="message-content">

        <div class="message-header">
            <span class="message-language">${data.language}</span>

            <div>
                <button class="btn btn-sm btn-outline-primary me-2" onclick="showComparison(${data.id})">
                Compare
                </button>

                <button class="btn btn-sm btn-outline-success" onclick="downloadCode(${data.id},'${data.language}')">
                Download
                </button>
            </div>
        </div>

        <div class="response-card">

            <div class="response-tabs">

                <button class="tab-button active" onclick="switchTab(${data.id},'brute')">Brute Force</button>

                <button class="tab-button" onclick="switchTab(${data.id},'optimized')">Optimized</button>

                <button class="tab-button" onclick="switchTab(${data.id},'complexity')">Complexity</button>

                <button class="tab-button" onclick="switchTab(${data.id},'explanation')">Explanation</button>

            </div>

            <div class="tab-content">

                <div id="tab-brute-${data.id}" class="tab-pane">
                    ${createCodeBlock(data.brute_force,data.language)}
                </div>

                <div id="tab-optimized-${data.id}" class="tab-pane" style="display:none;">
                    ${createCodeBlock(data.optimized,data.language)}
                </div>

                <div id="tab-complexity-${data.id}" class="tab-pane" style="display:none;">
                    ${formatComplexity(data.complexity)}
                </div>

                <div id="tab-explanation-${data.id}" class="tab-pane" style="display:none;">
                    ${formatExplanation(data.explanation)}
                </div>

            </div>

        </div>

    </div>
    `;

    chatMessages.appendChild(div);
    scrollToBottom();

    if(window.Prism)
        Prism.highlightAllUnder(div);

}

// Code Block
function createCodeBlock(code,language){

    const lang = language.toLowerCase();

    return `
    <div class="code-block">

        <pre><code class="language-${lang}">
${escapeHtml(code)}
</code></pre>

        <button class="btn btn-sm btn-secondary mt-2"
        onclick="copyCode(this)">
        Copy
        </button>

    </div>
    `;
}

// Copy Code
window.copyCode = function(btn){

    const code = btn.parentElement.querySelector('code').textContent;

    navigator.clipboard.writeText(code).then(()=>{

        const old = btn.innerText;
        btn.innerText = "Copied";

        setTimeout(()=>{
            btn.innerText = old;
        },2000);

    });

}

// Switch Tabs
window.switchTab = function(chatId,tab){

    const message = document.getElementById("message-"+chatId);

    message.querySelectorAll('.tab-pane').forEach(el=>{
        el.style.display="none";
    });

    const selected = document.getElementById("tab-"+tab+"-"+chatId);

    if(selected) selected.style.display="block";

    message.querySelectorAll('.tab-button').forEach(btn=>{
        btn.classList.remove('active');
    });

}

// 🔹 HISTORY API FIXED
async function loadChatHistory(){

    try{

        const res = await fetch('history');
        const data = await res.json();

        displayHistory(data.history);

    }catch(err){
        console.log(err);
    }

}

// 🔹 LOAD CHAT API FIXED
window.loadChat = async function(chatId){

    showLoading();

    try{

        const res = await fetch('history',{
            method:'POST',
            headers:{'Content-Type':'application/json'},
            body:JSON.stringify({id:chatId})
        });

        const data = await res.json();

        chatMessages.innerHTML="";

        addUserMessage(data.prompt);
        addAIResponse(data);

    }catch(err){

        showError("Failed to load chat");

    }finally{

        hideLoading();

    }

}