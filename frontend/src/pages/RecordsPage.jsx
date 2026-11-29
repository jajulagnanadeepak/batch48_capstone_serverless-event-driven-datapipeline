import React, { useEffect, useState } from 'react';
import { api } from '../services/api';
import { Database, RefreshCw, RotateCcw, Eye, ExternalLink } from 'lucide-react';

export default function RecordsPage() {
  const [events, setEvents] = useState([]);
  const [loading, setLoading] = useState(true);
  const [selectedEvent, setSelectedEvent] = useState(null);
  const [replayingId, setReplayingId] = useState(null);

  const fetchEvents = async () => {
    setLoading(true);
    try {
      const data = await api.getAllEvents(0, 50);
      setEvents(data);
    } catch (err) {
      console.error('Failed to fetch events:', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchEvents();
  }, []);

  const handleReplay = async (eventId) => {
    setReplayingId(eventId);
    try {
      await api.replayEvent(eventId);
      await fetchEvents();
    } catch (err) {
      alert('Replay failed: ' + (err.message || 'Error'));
    } finally {
      setReplayingId(null);
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h2 className="text-2xl font-bold text-white">MySQL Event Records</h2>
          <p className="text-sm text-slate-400">Direct inspectable records stored in MySQL table <code className="text-indigo-300">events</code></p>
        </div>
        <button
          onClick={fetchEvents}
          className="flex items-center space-x-2 px-4 py-2 bg-slate-800 hover:bg-slate-700 text-slate-200 text-xs font-semibold rounded-lg border border-slate-700 transition-colors w-fit"
        >
          <RefreshCw className={`w-3.5 h-3.5 ${loading ? 'animate-spin' : ''}`} />
          <span>Refresh MySQL Records</span>
        </button>
      </div>

      {events.length === 0 ? (
        <div className="glass-card p-12 rounded-2xl flex flex-col items-center justify-center text-center">
          <Database className="w-12 h-12 text-slate-600 mb-3" />
          <h3 className="text-lg font-bold text-slate-300 mb-1">MySQL Database Table is Empty</h3>
          <p className="text-xs text-slate-500 max-w-md">
            No events found in database. Ingest real events using the Data Ingestion tab to populate MySQL records.
          </p>
        </div>
      ) : (
        <div className="glass-card rounded-2xl overflow-hidden border border-slate-800">
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead className="bg-slate-900/90 text-slate-400 font-semibold border-b border-slate-800 uppercase tracking-wider">
                <tr>
                  <th className="p-4">Event ID</th>
                  <th className="p-4">Correlation ID</th>
                  <th className="p-4">Pipeline</th>
                  <th className="p-4">Status</th>
                  <th className="p-4">Duration</th>
                  <th className="p-4">S3 Processed URI</th>
                  <th className="p-4 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800/60 font-mono text-slate-300">
                {events.map((evt) => (
                  <tr key={evt.id} className="hover:bg-slate-800/40 transition-colors">
                    <td className="p-4 font-bold text-white">{evt.eventId}</td>
                    <td className="p-4 text-slate-400">{evt.correlationId}</td>
                    <td className="p-4">
                      <span className={`px-2 py-0.5 rounded text-[10px] font-bold ${
                        evt.pipelineType === 'SERVERLESS'
                          ? 'bg-indigo-500/20 text-indigo-300 border border-indigo-500/30'
                          : 'bg-emerald-500/20 text-emerald-300 border border-emerald-500/30'
                      }`}>
                        {evt.pipelineType}
                      </span>
                    </td>
                    <td className="p-4">
                      <span className={`px-2 py-0.5 rounded text-[10px] font-bold ${
                        evt.status === 'PROCESSED' ? 'bg-emerald-500/20 text-emerald-300' :
                        evt.status === 'FAILED' ? 'bg-rose-500/20 text-rose-300' :
                        evt.status === 'REPLAYED' ? 'bg-purple-500/20 text-purple-300' :
                        'bg-amber-500/20 text-amber-300'
                      }`}>
                        {evt.status}
                      </span>
                    </td>
                    <td className="p-4">{evt.processingTimeMs} ms</td>
                    <td className="p-4 text-slate-400 max-w-xs truncate" title={evt.s3ProcessedUri}>
                      {evt.s3ProcessedUri || 'N/A (Baseline)'}
                    </td>
                    <td className="p-4 text-right space-x-2">
                      <button
                        onClick={() => setSelectedEvent(evt)}
                        className="px-2.5 py-1 bg-slate-800 hover:bg-slate-700 text-slate-300 rounded-md text-[11px] font-sans inline-flex items-center space-x-1"
                      >
                        <Eye className="w-3 h-3" />
                        <span>Inspect</span>
                      </button>
                      <button
                        onClick={() => handleReplay(evt.eventId)}
                        disabled={replayingId === evt.eventId}
                        className="px-2.5 py-1 bg-indigo-600/30 hover:bg-indigo-600/50 text-indigo-300 rounded-md text-[11px] font-sans inline-flex items-center space-x-1 border border-indigo-500/30"
                      >
                        <RotateCcw className={`w-3 h-3 ${replayingId === evt.eventId ? 'animate-spin' : ''}`} />
                        <span>Replay</span>
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* Detail Modal */}
      {selectedEvent && (
        <div className="fixed inset-0 z-50 bg-black/70 backdrop-blur-sm flex items-center justify-center p-4">
          <div className="glass-card w-full max-w-2xl rounded-2xl p-6 space-y-4 max-h-[90vh] overflow-y-auto">
            <div className="flex items-center justify-between border-b border-slate-800 pb-3">
              <h3 className="text-lg font-bold text-white">Event Detail: {selectedEvent.eventId}</h3>
              <button onClick={() => setSelectedEvent(null)} className="text-slate-400 hover:text-white font-bold text-sm">✕</button>
            </div>

            <div className="space-y-3 text-xs">
              <div className="grid grid-cols-2 gap-3 bg-slate-900 p-3 rounded-xl">
                <div><span className="text-slate-500">Correlation ID:</span> <span className="text-white font-mono">{selectedEvent.correlationId}</span></div>
                <div><span className="text-slate-500">Status:</span> <span className="text-emerald-400 font-bold">{selectedEvent.status}</span></div>
                <div><span className="text-slate-500">Raw S3 URI:</span> <span className="text-indigo-300 font-mono">{selectedEvent.s3RawUri || 'N/A'}</span></div>
                <div><span className="text-slate-500">Processed S3 URI:</span> <span className="text-indigo-300 font-mono">{selectedEvent.s3ProcessedUri || 'N/A'}</span></div>
              </div>

              <div>
                <span className="text-slate-400 font-bold block mb-1">Raw Payload:</span>
                <pre className="p-3 bg-slate-950 border border-slate-800 rounded-xl text-emerald-400 font-mono text-[11px] overflow-x-auto">
                  {selectedEvent.payload}
                </pre>
              </div>

              {selectedEvent.transformedPayload && (
                <div>
                  <span className="text-slate-400 font-bold block mb-1">Transformed Payload:</span>
                  <pre className="p-3 bg-slate-950 border border-slate-800 rounded-xl text-sky-400 font-mono text-[11px] overflow-x-auto">
                    {selectedEvent.transformedPayload}
                  </pre>
                </div>
              )}
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
