document.addEventListener("DOMContentLoaded", () => {
    const urlInput = document.getElementById("urlInput");
    const crawlBtn = document.getElementById("crawlBtn");
    const crawlMessage = document.getElementById("crawlMessage");

    const questionInput = document.getElementById("questionInput");
    const askBtn = document.getElementById("askBtn");
    
    const resultSection = document.getElementById("resultSection");
    const answerText = document.getElementById("answerText");
    const sourcesList = document.getElementById("sourcesList");

    const globalError = document.getElementById("globalError");

    function showError(message) {
        globalError.textContent = message;
        globalError.classList.remove("hidden");
    }

    function hideError() {
        globalError.classList.add("hidden");
        globalError.textContent = "";
    }

    // Crawl Action
    crawlBtn.addEventListener("click", async () => {
        const url = urlInput.value.trim();
        if (!url) {
            showError("Please enter a valid URL.");
            return;
        }

        // Reset UI
        hideError();
        crawlMessage.classList.add("hidden");
        crawlMessage.textContent = "";
        crawlMessage.className = "message hidden"; // reset classes
        
        // Loading state
        const originalText = crawlBtn.textContent;
        crawlBtn.textContent = "Processing...";
        crawlBtn.disabled = true;
        askBtn.disabled = true;

        try {
            const response = await fetch("/api/embed", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({ url: url })
            });

            if (!response.ok) {
                let errorTxt = "An error occurred";
                try {
                    const errorJson = await response.json();
                    errorTxt = errorJson.error || errorJson.message || errorTxt;
                } catch (e) {
                    errorTxt = await response.text();
                }
                throw new Error(errorTxt || `Status ${response.status}`);
            }

            // Success
            crawlMessage.textContent = "✓ Website indexed successfully";
            crawlMessage.className = "message success";
            
        } catch (error) {
            showError(`Crawl failed: ${error.message}`);
        } finally {
            crawlBtn.textContent = originalText;
            crawlBtn.disabled = false;
            askBtn.disabled = false;
        }
    });

    // Ask Action
    askBtn.addEventListener("click", async () => {
        const question = questionInput.value.trim();
        if (!question) {
            showError("Please enter a question.");
            return;
        }

        // Reset UI
        hideError();
        resultSection.classList.add("hidden");
        answerText.textContent = "";
        sourcesList.innerHTML = "";
        
        // Loading state
        const originalText = askBtn.textContent;
        askBtn.textContent = "Processing...";
        askBtn.disabled = true;
        crawlBtn.disabled = true;

        try {
            const response = await fetch("/api/chat", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({ question: question })
            });

            if (!response.ok) {
                let errorTxt = "An error occurred";
                try {
                    const errorJson = await response.json();
                    errorTxt = errorJson.error || errorJson.message || errorTxt;
                } catch (e) {
                    errorTxt = await response.text();
                }
                throw new Error(errorTxt || `Status ${response.status}`);
            }

            const data = await response.json();
            
            // Populate results
            answerText.textContent = data.answer || "No answer provided.";
            
            if (data.sources && data.sources.length > 0) {
                data.sources.forEach(source => {
                    const li = document.createElement("li");
                    // Make it a clickable link if it looks like a URL
                    if(source.startsWith("http")) {
                        const a = document.createElement("a");
                        a.href = source;
                        a.textContent = source;
                        a.target = "_blank";
                        li.appendChild(a);
                    } else {
                        li.textContent = source;
                    }
                    sourcesList.appendChild(li);
                });
            } else {
                const li = document.createElement("li");
                li.textContent = "No sources available.";
                sourcesList.appendChild(li);
            }

            resultSection.classList.remove("hidden");
            
        } catch (error) {
            showError(`Chat failed: ${error.message}`);
        } finally {
            askBtn.textContent = originalText;
            askBtn.disabled = false;
            crawlBtn.disabled = false;
        }
    });
});
