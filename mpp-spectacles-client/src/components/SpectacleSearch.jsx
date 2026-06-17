import React, { useState } from 'react';

function SpectacleSearch({ onSearch, onClear }) {
    const [query, setQuery] = useState(''); // Handles local input text

    const handleSearchSubmit = (e) => {
        e.preventDefault(); // Stop page reload
        onSearch(query); // Pass the text to App.jsx to fetch from DB
    };

    const handleClearClick = () => {
        setQuery('');
        onClear(); // Reset the main view list to show everything
    };

    return (
        <div style={{ marginTop: '20px', padding: '15px', border: '1px solid #ddd', borderRadius: '5px', backgroundColor: '#f9f9f9' }}>
            <h3>Filter by Location</h3>
            <form onSubmit={handleSearchSubmit} style={{ display: 'flex', gap: '10px', alignItems: 'center' }}>
                <input
                    type="text"
                    placeholder="Enter location name..."
                    value={query}
                onChange={(e) => setQuery(e.target.value)}
                required
                style={{ padding: '8px', width: '300px', borderRadius: '4px', border: '1px solid #ccc' }}
                />
                <button type="submit" style={{ backgroundColor: '#2196F3', color: 'white', padding: '8px 15px', border: 'none', cursor: 'pointer', borderRadius: '4px' }}>
                    Search
                </button>
                <button type="button" onClick={handleClearClick} style={{ backgroundColor: '#f44336', color: 'white', padding: '8px 15px', border: 'none', cursor: 'pointer', borderRadius: '4px' }}>
                    Reset
                </button>
            </form>
        </div>
    );
}

export default SpectacleSearch;