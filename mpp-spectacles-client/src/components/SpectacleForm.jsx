import React, { useState, useEffect } from 'react';

function SpectacleForm({ onSave, currentSpectacle, clearSelection }) {
    // Local state for each input field
    const [name, setName] = useState('');
    const [startDate, setStartDate] = useState('');
    const [duration, setDuration] = useState('');
    const [capacity, setCapacity] = useState('');
    const [location, setLocation] = useState('');

    // If we receive an existing spectacle via props (Edit mode), populate the fields
    useEffect(() => {
        if (currentSpectacle) {
            setName(currentSpectacle.name);
            // Strip seconds/milliseconds to match HTML datetime-local input requirements safely
            setStartDate(currentSpectacle.start_date.substring(0, 16));
            setDuration(currentSpectacle.duration);
            setCapacity(currentSpectacle.capacity);
            setLocation(currentSpectacle.location);
        } else {
            resetForm();
        }
    }, [currentSpectacle]);

    const resetForm = () => {
        setName('');
        setStartDate('');
        setDuration('');
        setCapacity('');
        setLocation('');
    };

    const handleSubmit = (e) => {
        e.preventDefault(); // Stop the page from reloading

        // Construct the payload object
        const spectacleData = {
            name,
            start_date: startDate,
            duration: parseInt(duration),
            capacity: parseInt(capacity),
            location
        };

        // Include the ID if we are currently editing an item
        if (currentSpectacle) {
            spectacleData.id = currentSpectacle.id;
        }

        onSave(spectacleData);
        resetForm();
    };

    return (
        <div style={{ marginTop: '20px', padding: '15px', border: '1px solid #ccc', borderRadius: '5px', backgroundColor: '#3a3a3a' }}>
            <h2>{currentSpectacle ? 'Edit Spectacle' : ' Add New Spectacle'}</h2>
            <form onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '10px', maxWidth: '400px' }}>

                <label>
                    Spectacle Name:
                    <input type="text" value={name} onChange={(e) => setName(e.target.value)} required style={{ width: '100%', padding: '5px' }} />
                </label>

                <label>
                    Start Date & Time:
                    <input type="datetime-local" value={startDate} onChange={(e) => setStartDate(e.target.value)} required style={{ width: '100%', padding: '5px' }} />
                </label>

                <label>
                    Duration (minutes):
                    <input type="number" value={duration} onChange={(e) => setDuration(e.target.value)} required style={{ width: '100%', padding: '5px' }} />
                </label>

                <label>
                    Capacity:
                    <input type="number" value={capacity} onChange={(e) => setCapacity(e.target.value)} required style={{ width: '100%', padding: '5px' }} />
                </label>

                <label>
                    Location:
                    <input type="text" value={location} onChange={(e) => setLocation(e.target.value)} required style={{ width: '100%', padding: '5px' }} />
                </label>

                <div style={{ display: 'flex', gap: '10px' }}>
                    <button type="submit" style={{ backgroundColor: '#4CAF50', color: 'white', padding: '10px', border: 'none', cursor: 'pointer', borderRadius: '3px', flex: 1 }}>
                        {currentSpectacle ? 'Update' : 'Save'}
                    </button>
                    {currentSpectacle && (
                        <button type="button" onClick={clearSelection} style={{ backgroundColor: '#888', color: 'white', padding: '10px', border: 'none', cursor: 'pointer', borderRadius: '3px', flex: 1 }}>
                            Cancel Edit
                        </button>
                    )}
                </div>
            </form>
        </div>
    );
}

export default SpectacleForm;