/**
 * Codegle - Game Logic
 * Handles line selection, guess submission, hints
 */

let selectedLine = null;

// ── Line selection ────────────────────────────────────────────
function selectLine(lineNum) {
    if (!GAME_ACTIVE) return;

    // Deselect previous
    document.querySelectorAll('.code-line').forEach(el => {
        el.classList.remove('line-selected');
    });

    selectedLine = lineNum;

    const lineEl = document.getElementById('line-' + lineNum);
    if (lineEl) lineEl.classList.add('line-selected');

    // Show confirm modal
    document.getElementById('selectedLineNum').textContent = lineNum;
    document.getElementById('confirmModal').style.display = 'block';
    document.getElementById('modalOverlay').style.display  = 'block';
}

function closeModal() {
    document.getElementById('confirmModal').style.display = 'none';
    document.getElementById('modalOverlay').style.display  = 'none';
    // Deselect
    document.querySelectorAll('.code-line').forEach(el => {
        el.classList.remove('line-selected');
    });
    selectedLine = null;
}

function confirmGuess() {
    if (!selectedLine || !GAME_ACTIVE) return;
    closeModal();
    submitGuess(selectedLine);
}

// ── Submit guess ──────────────────────────────────────────────
async function submitGuess(line) {
    const btn = document.getElementById('hintBtn');
    if (btn) btn.disabled = true;

    try {
        const resp = await fetch('/guess', {
            method: 'POST',
            headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
            body: 'line=' + line
        });

        if (!resp.ok) throw new Error('Request failed');
        const data = await resp.json();

        if (data.error) {
            console.warn('Guess error:', data.error);
            if (btn) btn.disabled = false;
            return;
        }

        // Mark guessed line
        const lineEl = document.getElementById('line-' + line);
        if (lineEl) lineEl.classList.add('line-guessed');

        // Refresh guess history
        renderGuesses(data.guesses);

        // Update attempt dots
        updateDots(data.attempts, data.maxAttempts, data.correct);

        if (data.correct || data.gameOver) {
            // Show the correct line
            if (data.correctLine) {
                const correctEl = document.getElementById('line-' + data.correctLine);
                if (correctEl) {
                    correctEl.classList.remove('line-guessed', 'line-selected');
                    correctEl.classList.add(data.correct ? 'line-correct' : 'line-revealed');

                    const indicator = document.createElement('span');
                    indicator.className = 'line-indicator';
                    indicator.textContent = '🐛';
                    correctEl.appendChild(indicator);

                    // Make all line numbers non-clickable
                    document.querySelectorAll('.line-number').forEach(n => {
                        n.classList.remove('clickable');
                        n.classList.add('no-click');
                        n.onclick = null;
                    });
                }
            }

            // Show result panel
            showResultPanel(data);

            // Hide hint button
            const hintsRow = document.querySelector('.hints-row');
            if (hintsRow) hintsRow.style.display = 'none';

        } else {
            if (btn) btn.disabled = false;
        }

    } catch (err) {
        console.error('submitGuess error:', err);
        if (btn) btn.disabled = false;
    }
}

// ── Render guesses ────────────────────────────────────────────
function renderGuesses(guesses) {
    let container = document.getElementById('guessHistory');

    if (!container) {
        container = document.createElement('div');
        container.id = 'guessHistory';
        container.className = 'guess-history';

        const title = document.createElement('h3');
        title.className = 'guess-history-title';
        title.textContent = 'Your guesses';
        container.appendChild(title);

        const codePanel = document.querySelector('.code-panel');
        if (codePanel) codePanel.after(container);
    }

    // Remove old rows
    container.querySelectorAll('.guess-row').forEach(r => r.remove());

    guesses.forEach(g => {
        const row = document.createElement('div');
        row.className = 'guess-row guess-' + g.feedback.toLowerCase();

        let icon, msg;
        if (g.correct) {
            icon = '✅'; msg = 'Correct! Bug found!';
        } else if (g.feedback === 'TOO_LOW') {
            icon = '⬆️'; msg = 'Too low — bug is lower down';
        } else {
            icon = '⬇️'; msg = 'Too high — bug is higher up';
        }

        row.innerHTML =
            '<span class="guess-line">Line <strong>' + g.line + '</strong></span>' +
            '<span class="guess-feedback">' + icon + ' ' + msg + '</span>';

        container.appendChild(row);
    });
}

// ── Update attempt dots ───────────────────────────────────────
function updateDots(attempts, maxAttempts, solved) {
    const dots = document.querySelectorAll('.attempt-dot');
    dots.forEach((dot, i) => {
        dot.className = 'attempt-dot';
        if (i < attempts) {
            dot.classList.add(solved && i === attempts - 1 ? 'dot-solved' : 'dot-used');
        } else {
            dot.classList.add('dot-empty');
        }
    });

    const attemptsText = document.querySelector('.attempts-text');
    if (attemptsText) {
        const left = maxAttempts - attempts;
        if (solved) {
            attemptsText.innerHTML = '<span class="text-success">✓ Solved!</span>';
        } else if (left <= 0) {
            attemptsText.innerHTML = '<span class="text-error">✗ Game Over</span>';
        } else {
            attemptsText.textContent = left + ' left';
        }
    }
}

// ── Show result panel ─────────────────────────────────────────
function showResultPanel(data) {
    let panel = document.getElementById('resultPanel');

    if (!panel) {
        panel = document.createElement('div');
        panel.id = 'resultPanel';
        panel.className = 'result-panel';
        document.querySelector('.game-container').appendChild(panel);
    }

    const iconHtml  = data.correct ? '🎉' : '💀';
    const titleHtml = data.correct ? 'Bug Found!' : 'Bug Escaped!';

    let solvedHtml = '';
    if (data.correct) {
        solvedHtml = `
            <div class="result-solved">
                <div class="result-icon">${iconHtml}</div>
                <h2>${titleHtml}</h2>
                <p class="result-score">Score: <strong>${data.score}</strong></p>
                <p class="result-attempts">Solved in <strong>${data.attempts}</strong> attempt(s)</p>
            </div>`;
    } else {
        solvedHtml = `
            <div class="result-failed">
                <div class="result-icon">${iconHtml}</div>
                <h2>${titleHtml}</h2>
                <p>The bug was on line <strong>${data.correctLine}</strong></p>
            </div>`;
    }

    const descHtml = data.bugDescription
        ? `<div class="result-explanation">
               <h4>The Bug:</h4>
               <p>${escapeHtml(data.bugDescription)}</p>
               ${data.fixedCode ? `
               <div class="fixed-code-block">
                   <div class="code-header"><span class="code-filename">✅ Fixed Code</span></div>
                   <pre class="fixed-code"><code>${escapeHtml(data.fixedCode)}</code></pre>
               </div>` : ''}
           </div>`
        : '';

    const registerHint = !IS_LOGGED_IN
        ? `<a href="/register" class="btn btn-outline">💾 Save your progress — Register!</a>`
        : '';

    panel.innerHTML = `
        ${solvedHtml}
        ${descHtml}
        <div class="result-actions">
            <a href="/leaderboard" class="btn btn-primary">🏆 Leaderboard</a>
            ${registerHint}
        </div>`;

    panel.style.display = 'block';
    panel.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
}

function escapeHtml(str) {
    return str
        .replace(/&/g,'&amp;')
        .replace(/</g,'&lt;')
        .replace(/>/g,'&gt;')
        .replace(/"/g,'&quot;');
}

// ── Hints ─────────────────────────────────────────────────────
async function requestHint() {
    const btn = document.getElementById('hintBtn');
    const display = document.getElementById('hintDisplay');

    const hintsUsed = parseInt(btn.getAttribute('data-used') || '0');
    if (hintsUsed >= 3) {
        btn.disabled = true;
        btn.textContent = '💡 No hints left';
        return;
    }

    btn.disabled = true;

    try {
        const resp = await fetch('/hint', {
            method: 'POST',
            headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
        });

        if (!resp.ok) throw new Error('Request failed');
        const data = await resp.json();

        if (data.error) {
            btn.disabled = false;
            return;
        }

        btn.setAttribute('data-used', data.hintsUsed);
        const left = 3 - data.hintsUsed;
        document.getElementById('hintsLeft').textContent = left;

        display.textContent = '💡 ' + data.hint;
        display.style.display = 'block';

        if (left <= 0) {
            btn.disabled = true;
            btn.textContent = '💡 No hints left';
        } else {
            btn.disabled = false;
        }

    } catch (err) {
        console.error('hint error:', err);
        btn.disabled = false;
    }
}

// ── Keyboard shortcut: Escape closes modal ────────────────────
document.addEventListener('keydown', e => {
    if (e.key === 'Escape') closeModal();
});