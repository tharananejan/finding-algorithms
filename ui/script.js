const SIZE = 16;
let isDrawing = false;
let mode = 'draw'; // 'draw' or 'erase'
let currentBrush = 'block'; // 'block', 'wall-n', 'wall-e', 'wall-s', 'wall-w'
let cells = [];

const grid = document.getElementById('maze-grid');

// Initialize grid
function initGrid() {
    grid.innerHTML = '';
    cells = [];
    for (let r = 0; r < SIZE; r++) {
        cells[r] = [];
        for (let c = 0; c < SIZE; c++) {
            const cell = document.createElement('div');
            cell.className = 'cell';
            cell.dataset.r = r;
            cell.dataset.c = c;
            
            // Outer walls
            if (r === 0) cell.classList.add('wall-n');
            if (r === SIZE - 1) cell.classList.add('wall-s');
            if (c === 0) cell.classList.add('wall-w');
            if (c === SIZE - 1) cell.classList.add('wall-e');

            if (r === 15 && c === 0) cell.classList.add('start');
            if ((r === 7 || r === 8) && (c === 7 || c === 8)) cell.classList.add('goal');

            // Interaction
            cell.addEventListener('mousedown', handleCellClick);
            cell.addEventListener('mouseenter', handleCellEnter);
            
            grid.appendChild(cell);
            cells[r][c] = cell;
        }
    }
}

grid.addEventListener('mousedown', () => isDrawing = true);
document.addEventListener('mouseup', () => isDrawing = false);

function handleCellClick(e) {
    toggleWall(e.target);
}

function handleCellEnter(e) {
    if (isDrawing) {
        toggleWall(e.target);
    }
}

function toggleWall(cell) {
    if (mode === 'draw') {
        if (currentBrush === 'block') {
            cell.classList.add('wall-n', 'wall-e', 'wall-s', 'wall-w');
        } else {
            cell.classList.add(currentBrush);
        }
    } else {
        if (currentBrush === 'block') {
            cell.classList.remove('wall-n', 'wall-e', 'wall-s', 'wall-w');
        } else {
            cell.classList.remove(currentBrush);
        }
    }
}

function getMazeData() {
    const data = [];
    for (let r = 0; r < SIZE; r++) {
        for (let c = 0; c < SIZE; c++) {
            let mask = 0;
            const cell = cells[r][c];
            
            // Read self walls
            if (cell.classList.contains('wall-n')) mask |= 1;
            if (cell.classList.contains('wall-e')) mask |= 2;
            if (cell.classList.contains('wall-s')) mask |= 4;
            if (cell.classList.contains('wall-w')) mask |= 8;
            
            // Read neighbor walls to ensure consistency
            if (r > 0 && cells[r-1][c].classList.contains('wall-s')) mask |= 1;
            if (c > 0 && cells[r][c-1].classList.contains('wall-e')) mask |= 8;
            if (r < SIZE-1 && cells[r+1][c].classList.contains('wall-n')) mask |= 4;
            if (c < SIZE-1 && cells[r][c+1].classList.contains('wall-w')) mask |= 2;
            
            data.push(mask);
        }
    }
    return data;
}

function resetVisuals() {
    for(let r=0; r<SIZE; r++) {
        for(let c=0; c<SIZE; c++) {
            cells[r][c].classList.remove('visited', 'path', 'mouse');
        }
    }
}

// Controls
document.getElementById('mode-draw').addEventListener('click', (e) => {
    mode = 'draw';
    e.target.classList.add('active');
    document.getElementById('mode-erase').classList.remove('active');
});

document.getElementById('mode-erase').addEventListener('click', (e) => {
    mode = 'erase';
    e.target.classList.add('active');
    document.getElementById('mode-draw').classList.remove('active');
});

document.querySelectorAll('.brush-btn').forEach(btn => {
    btn.addEventListener('click', (e) => {
        document.querySelectorAll('.brush-btn').forEach(b => b.classList.remove('active'));
        const targetBtn = e.target.closest('.brush-btn');
        targetBtn.classList.add('active');
        currentBrush = targetBtn.dataset.wall;
    });
});

document.getElementById('btn-clear').addEventListener('click', () => {
    initGrid();
});

document.getElementById('btn-solve').addEventListener('click', async () => {
    const btn = document.getElementById('btn-solve');
    const algo = document.getElementById('algorithm').value;
    const statsBox = document.getElementById('stats');
    
    resetVisuals();
    btn.disabled = true;
    btn.innerText = 'Solving...';
    
    const mazeData = getMazeData();
    
    try {
        const response = await fetch('/api/solve', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ algorithm: parseInt(algo), maze: mazeData })
        });
        
        const result = await response.json();
        
        if (response.ok) {
            statsBox.classList.remove('hidden');
            document.getElementById('stat-steps').innerText = result.steps;
            document.getElementById('stat-status').innerText = result.reachedGoal ? 'Goal Reached!' : 'Failed / Stuck';
            
            animateResult(result.visited, result.path);
        } else {
            alert('Error: ' + result.error);
        }
    } catch (err) {
        alert('Failed to connect to server: ' + err.message);
    } finally {
        btn.disabled = false;
        btn.innerText = 'Solve Maze';
    }
});

async function animateResult(visited, path) {
    // Show visited cells quickly
    for (let pos of visited) {
        const r = Math.floor(pos / 16);
        const c = pos % 16;
        cells[r][c].classList.add('visited');
        // await new Promise(res => setTimeout(res, 5)); // Uncomment for slow fill
    }
    
    // Animate path
    for (let pos of path) {
        const r = Math.floor(pos / 16);
        const c = pos % 16;
        cells[r][c].classList.add('path', 'mouse');
        await new Promise(res => setTimeout(res, 50));
        cells[r][c].classList.remove('mouse');
    }
    
    // Leave mouse at end
    if (path.length > 0) {
        const last = path[path.length - 1];
        cells[Math.floor(last / 16)][last % 16].classList.add('mouse');
    }
}

// Start
initGrid();
