import React from 'react';

function SpectacleTable({ spectacles,onEdit, onDelete }) {
    if (spectacles.length === 0) {
        return <p>No spectacles available at the moment.</p>;
    }

    return (
        <div style={{ marginTop: '20px' }}>
            <h2>📋 Available Spectacles</h2>
            <table border="1" cellPadding="10" style={{ width: '100%', borderCollapse: 'collapse', textAlign: 'left' }}>
                <thead>
                <tr style={{ backgroundColor: '#f2f2f2' }}>
                    <th>ID</th>
                    <th>Name</th>
                    <th>Start Date</th>
                    <th>Duration (min)</th>
                    <th>Capacity</th>
                    <th>Location</th>
                    <th>Actions</th>
                </tr>
                </thead>
                <tbody>
                {spectacles.map((spectacle) => (
                    <tr key={spectacle.id}>
                        <td>{spectacle.id}</td>
                        <td>{spectacle.name}</td>
                        <td>{new Date(spectacle.start_date).toLocaleString()}</td>
                        <td>{spectacle.duration}</td>
                        <td>{spectacle.capacity}</td>
                        <td>{spectacle.location}</td>
                        <td>
                            <button
                                onClick={() => onEdit(spectacle)}
                                style={{ backgroundColor: '#008CBA', color: 'white', border: 'none', padding: '5px 10px', cursor: 'pointer', borderRadius: '3px', marginRight: '5px' }}
                            >
                                Edit
                            </button>
                            <button
                                onClick={() => onDelete(spectacle.id)}
                                style={{ backgroundColor: '#ff4d4d', color: 'white', border: 'none', padding: '5px 10px', cursor: 'pointer', borderRadius: '3px' }}
                            >
                                Delete
                            </button>
                        </td>
                    </tr>
                ))}
                </tbody>
            </table>
        </div>
    );
}

export default SpectacleTable;