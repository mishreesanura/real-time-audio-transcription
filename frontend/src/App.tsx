import AudioVisualizer from "./components/AudioVisualizer";

function App() {
  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-950 via-slate-900 to-indigo-950">
      <div className="container mx-auto px-4 py-8">
        <header className="text-center mb-12">
          <h1 className="text-5xl font-bold text-transparent bg-clip-text bg-gradient-to-r from-indigo-400 to-purple-500 mb-4">
            Real-Time Audio Transcription
          </h1>
        </header>
        <main>
          <AudioVisualizer className="py-8" />
        </main>
      </div>
    </div>
  );
}

export default App;
