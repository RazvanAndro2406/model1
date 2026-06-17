import { useState, useEffect } from 'react';

export function useSpectacles() {
    const [spectacles, setSpectacles] = useState([]);
    const [editingSpectacle, setEditingSpectacle] = useState(null);
    const API_URL = 'http://localhost:8080/mpp/spectacles';

    const loadSpectacles = () => {
        fetch(API_URL)
            .then(response => {
                if (!response.ok) throw new Error('Failed to load data');
                return response.json();
            })
            .then(data => setSpectacles(data))
            .catch(error => console.error('Error fetching data:', error));
    };

    const handleSearchLocation = (location) => {
        fetch(`${API_URL}/search?location=${encodeURIComponent(location)}`)
            .then(response => {
                if (!response.ok) throw new Error('Search failed');
                return response.json();
            })
            .then(data => setSpectacles(data))
            .catch(error => console.error('Search network error:', error));
    };

    const handleSaveSpectacle = (spectacleData) => {
        const isEdit = spectacleData.id !== undefined;
        const url = isEdit ? `${API_URL}/${spectacleData.id}` : API_URL;
        const method = isEdit ? 'PUT' : 'POST';

        fetch(url, {
            method: method,
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(spectacleData)
        })
            .then(response => {
                if (!response.ok) throw new Error('Operation failed');
                alert(isEdit ? 'Spectacle updated successfully!' : 'Spectacle created successfully!');
                setEditingSpectacle(null);
            })
            .catch(error => alert('Error: ' + error.message));
    };

    const handleDelete = (id) => {
        if (window.confirm(`Are you sure you want to delete spectacle #${id}?`)) {
            fetch(`${API_URL}/${id}`, { method: 'DELETE' })
                .then(response => {
                    if (!response.ok) alert('Failed to delete resource.');
                })
                .catch(error => console.error('Error deleting:', error));
        }
    };

    // Preluarea initiala a datelor
    useEffect(() => {
        loadSpectacles();
    }, []);

    // Ascultarea schimbarilor prin WebSocket
    useEffect(() => {
        const ws = new WebSocket('ws://localhost:8080/spectacles');

        ws.onmessage = (event) => {
            if (event.data === 'UPDATE') {
                loadSpectacles();
            }
        };

        return () => {
            if (ws.readyState === WebSocket.OPEN) ws.close();
        };
    }, []);

    // Returnăm un obiect cu tot ce are nevoie componenta vizuală
    return {
        spectacles,
        editingSpectacle,
        setEditingSpectacle,
        loadSpectacles,
        handleSearchLocation,
        handleSaveSpectacle,
        handleDelete
    };
}