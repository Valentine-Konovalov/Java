document.addEventListener('DOMContentLoaded', () => {
    setupDragAndDrop();
    setupEditableTierNames();
});

function apiUrl(path) {
    return new URL(path, window.location.origin).toString();
}

let tierGamerDragActive = false;
let tierGamerScrollTimer = null;

function setupDragAndDrop() {
    let draggedItemId = null;
    let draggedCatalogIgdbId = null;
    let draggedCard = null;

    document.querySelectorAll('.draggable-game a, .draggable-game img, .catalog-draggable-game a, .catalog-draggable-game img').forEach(element => {
        element.setAttribute('draggable', 'false');
        element.addEventListener('dragstart', event => event.preventDefault());
    });

    document.querySelectorAll('.draggable-game').forEach(card => {
        card.addEventListener('dragstart', event => {
            draggedItemId = card.dataset.itemId;
            draggedCatalogIgdbId = null;
            draggedCard = card;
            card.classList.add('dragging');
            tierGamerDragActive = true;
            event.dataTransfer.effectAllowed = 'move';
            event.dataTransfer.setData('application/x-tiergamer-item', draggedItemId);
            event.dataTransfer.setData('text/plain', 'item:' + draggedItemId);
        });

        card.addEventListener('dragend', () => {
            if (draggedCard) draggedCard.classList.remove('dragging');
            tierGamerDragActive = false;
            clearDropHighlights();
            draggedItemId = null;
            draggedCatalogIgdbId = null;
            draggedCard = null;
        });
    });

    document.querySelectorAll('.catalog-draggable-game').forEach(card => {
        card.addEventListener('dragstart', event => {
            draggedItemId = null;
            draggedCatalogIgdbId = card.dataset.igdbId;
            draggedCard = card;
            card.classList.add('dragging-catalog');
            tierGamerDragActive = true;
            event.dataTransfer.effectAllowed = 'copy';
            event.dataTransfer.setData('application/x-tiergamer-igdb', draggedCatalogIgdbId);
            event.dataTransfer.setData('text/plain', 'game:' + draggedCatalogIgdbId);
        });

        card.addEventListener('dragend', () => {
            card.classList.remove('dragging-catalog');
            tierGamerDragActive = false;
            clearDropHighlights();
            draggedItemId = null;
            draggedCatalogIgdbId = null;
            draggedCard = null;
        });
    });

    document.querySelectorAll('.drop-zone').forEach(zone => {
        zone.addEventListener('dragover', event => {
            event.preventDefault();
            autoScrollDuringDrag(event.clientY);
            zone.classList.add('drag-over');
            event.dataTransfer.dropEffect = draggedCatalogIgdbId ? 'copy' : 'move';

            const dragging = document.querySelector('.draggable-game.dragging');
            if (!dragging) return;

            const afterElement = getDragAfterElement(zone, event.clientX, event.clientY);
            if (afterElement == null) {
                zone.appendChild(dragging);
            } else {
                zone.insertBefore(dragging, afterElement);
            }
        });

        zone.addEventListener('dragleave', event => {
            if (!zone.contains(event.relatedTarget)) {
                zone.classList.remove('drag-over');
            }
        });

        zone.addEventListener('drop', async event => {
            event.preventDefault();
            zone.classList.remove('drag-over');

            const igdbId = draggedCatalogIgdbId || event.dataTransfer.getData('application/x-tiergamer-igdb') || parseTypedData(event.dataTransfer.getData('text/plain'), 'game');
            if (igdbId) {
                await addCatalogGameToColumn(igdbId, zone.dataset.columnId);
                return;
            }

            const itemId = draggedItemId || event.dataTransfer.getData('application/x-tiergamer-item') || parseTypedData(event.dataTransfer.getData('text/plain'), 'item');
            if (!itemId) return;

            const cards = Array.from(zone.querySelectorAll('.draggable-game'));
            const targetPosition = Math.max(1, cards.findIndex(card => card.dataset.itemId === itemId) + 1);
            const targetColumnId = Number(zone.dataset.columnId);

            try {
                const response = await fetch(apiUrl(`/api/items/${itemId}/position`), {
                    method: 'PATCH',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ targetColumnId, targetPosition })
                });
                if (!response.ok) throw new Error(await response.text());
            } catch (error) {
                console.error('Cannot save item position', error);
                window.location.reload();
            }
        });
    });

    document.addEventListener('wheel', event => {
        if (!tierGamerDragActive) return;
        window.scrollBy({ top: event.deltaY, behavior: 'auto' });
    }, { passive: true, capture: true });
}

function autoScrollDuringDrag(pointerY) {
    if (!tierGamerDragActive) return;
    const edge = 90;
    const speed = 24;
    if (pointerY < edge) {
        window.scrollBy(0, -speed);
    } else if (window.innerHeight - pointerY < edge) {
        window.scrollBy(0, speed);
    }
}

function parseTypedData(value, type) {
    if (!value) return '';
    const prefix = type + ':';
    return value.startsWith(prefix) ? value.substring(prefix.length) : '';
}

async function addCatalogGameToColumn(igdbId, columnId) {
    const tierListId = document.body.dataset.tierlistId;
    try {
        const response = await fetch(apiUrl(`/api/tierlists/${tierListId}/games`), {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ igdbId: Number(igdbId), columnId: Number(columnId) })
        });
        if (!response.ok) throw new Error(await response.text());
        window.location.href = window.location.pathname + window.location.search;
    } catch (error) {
        console.error('Cannot add game to tier', error);
        console.warn('Операцію не вдалося виконати без перезавантаження.');
        window.location.assign(window.location.pathname + window.location.search);
    }
}

function clearDropHighlights() {
    document.querySelectorAll('.drop-zone').forEach(zone => zone.classList.remove('drag-over'));
}

function getDragAfterElement(container, x, y) {
    const draggableElements = [...container.querySelectorAll('.draggable-game:not(.dragging)')];

    return draggableElements.reduce((closest, child) => {
        const box = child.getBoundingClientRect();
        const offset = x - box.left - box.width / 2;
        if (offset < 0 && offset > closest.offset) {
            return { offset, element: child };
        }
        return closest;
    }, { offset: Number.NEGATIVE_INFINITY }).element;
}

function setupEditableTierNames() {
    document.querySelectorAll('.editable-tier-name').forEach(label => {
        let originalValue = label.textContent.trim();

        label.addEventListener('focus', () => {
            originalValue = label.textContent.trim();
            selectElementText(label);
        });

        label.addEventListener('keydown', event => {
            if (event.key === 'Enter') {
                event.preventDefault();
                label.blur();
            }
            if (event.key === 'Escape') {
                label.textContent = originalValue;
                label.blur();
            }
        });

        label.addEventListener('blur', async () => {
            const newValue = label.textContent.trim() || originalValue;
            label.textContent = newValue;
            if (newValue === originalValue) return;

            try {
                const response = await fetch(apiUrl(`/api/columns/${label.dataset.columnId}?name=${encodeURIComponent(newValue)}`), {
                    method: 'PUT'
                });
                if (!response.ok) throw new Error('save failed');
                originalValue = newValue;
            } catch (error) {
                label.textContent = originalValue;
                alert('Не вдалося зберегти назву тиру.');
            }
        });
    });
}

function selectElementText(element) {
    const range = document.createRange();
    range.selectNodeContents(element);
    const selection = window.getSelection();
    selection.removeAllRanges();
    selection.addRange(range);
}
