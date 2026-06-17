import { useSpectacles } from './hooks/useSpectacles';
import SpectacleTable from './components/SpectacleTable';
import SpectacleForm from './components/SpectacleForm';
import SpectacleSearch from './components/SpectacleSearch';

function App() {
    // Extragem toate datele si functiile din hook-ul nostru custom
    const {
        spectacles,
        editingSpectacle,
        setEditingSpectacle,
        loadSpectacles,
        handleSearchLocation,
        handleSaveSpectacle,
        handleDelete
    } = useSpectacles();

    // Codul contine acum doar design-ul si structura paginii (aspectul)
    return (
        <div style={{ padding: '30px', fontFamily: 'Arial, sans-serif', maxWidth: '1000px', margin: '0 auto' }}>
            <h1> Spectacles Management Application</h1>
            <hr />

            <SpectacleForm
                onSave={handleSaveSpectacle}
                currentSpectacle={editingSpectacle}
                clearSelection={() => setEditingSpectacle(null)}
            />

            <SpectacleSearch
                onSearch={handleSearchLocation}
                onClear={loadSpectacles}
            />

            <SpectacleTable
                spectacles={spectacles}
                onEdit={(s) => setEditingSpectacle(s)}
                onDelete={handleDelete}
            />
        </div>
    );
}

export default App;