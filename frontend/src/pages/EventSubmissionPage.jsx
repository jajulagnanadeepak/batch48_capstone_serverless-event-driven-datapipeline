import React, { useState } from 'react';
import { api } from '../services/api';
import { Send, Zap, Layers, CheckCircle, AlertTriangle } from 'lucide-react';

export default function EventSubmissionPage() {
  const [eventType, setEventType] = useState('TELEMETRY_STREAM');
  const [sourceSystem, setSourceSystem] = useState('SENSOR_GRID_NODE_1');
  const [payload, setPayload] = useState('{\n  "temperature": 28.5,\n  "humidity": 62.4,\n  "pressure": 1013.25\n}');
  const [pipelineType, setPipelineType] = useState('SERVERLESS');

  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState(null);
  const [error, setError] = useState(null);
  const [batchLoading, setBatchLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setResult(null);
    setError(null);

    try {
      // Validate JSON syntax
      JSON.parse(payload);
      const res = await api.submitEvent({
        eventType,
        sourceSystem,
        payload,
        pipelineType
      });
      setResult(res);
    } catch (err) {
      setError(err.response?.data?.message || err.message || 'Invalid JSON or API error');
    } finally {
      setLoading(false);
    }
  };

  const handleBatchIngest = async (count) => {
    setBatchLoading(true);
    setResult(null);
    setError(null);
    try {
      const resList = await api.submitBatchEvents(count, pipelineType);
      setResult({
        batchSuccess: true,
        count: resList.length,
        message: `Successfully ingested ${resList.length} events into ${pipelineType} pipeline!`
      });
    } catch (err) {
      setError(err.message || 'Batch ingestion error');
    } finally {
      setBatchLoading(false);
    }
  };

  return (
    <div className="space-y-6 max-w-4xl mx-auto">
      <div>
        <h2 className="text-2xl font-bold text-white">Event Ingestion & Load Generator</h2>
        <p className="text-sm text-slate-400">Submit single event requests or trigger benchmark load streams into MySQL & AWS SQS</p>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Main Form */}
        <div className="glass-card p-6 rounded-2xl lg:col-span-2 space-y-4">
          <h3 className="text-lg font-bold text-white mb-2">Single Event Submission</h3>
          <form onSubmit={handleSubmit} className="space-y-4">
            <div>
              <label className="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1">Pipeline Pathway</label>
              <div className="grid grid-cols-2 gap-3">
                <button
                  type="button"
                  onClick={() => setPipelineType('SERVERLESS')}
                  className={`px-4 py-2.5 rounded-xl border text-xs font-bold transition-all flex items-center justify-center space-x-2 ${
                    pipelineType === 'SERVERLESS'
                      ? 'bg-indigo-600/30 border-indigo-500 text-indigo-300'
                      : 'bg-slate-900/60 border-slate-800 text-slate-400 hover:border-slate-700'
                  }`}
                >
                  <Zap className="w-4 h-4" />
                  <span>AWS Serverless Pipeline (O3)</span>
                </button>
                <button
                  type="button"
                  onClick={() => setPipelineType('BASELINE')}
                  className={`px-4 py-2.5 rounded-xl border text-xs font-bold transition-all flex items-center justify-center space-x-2 ${
                    pipelineType === 'BASELINE'
                      ? 'bg-emerald-600/30 border-emerald-500 text-emerald-300'
                      : 'bg-slate-900/60 border-slate-800 text-slate-400 hover:border-slate-700'
                  }`}
                >
                  <Layers className="w-4 h-4" />
                  <span>Always-On Baseline (O2)</span>
                </button>
              </div>
            </div>

            <div className="grid grid-cols-2 gap-4">
              <div>
                <label className="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1">Event Type</label>
                <input
                  type="text"
                  value={eventType}
                  onChange={(e) => setEventType(e.target.value)}
                  className="w-full px-3.5 py-2 rounded-xl bg-slate-900 border border-slate-800 text-white text-sm focus:outline-none focus:border-indigo-500"
                  required
                />
              </div>

              <div>
                <label className="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1">Source System</label>
                <input
                  type="text"
                  value={sourceSystem}
                  onChange={(e) => setSourceSystem(e.target.value)}
                  className="w-full px-3.5 py-2 rounded-xl bg-slate-900 border border-slate-800 text-white text-sm focus:outline-none focus:border-indigo-500"
                  required
                />
              </div>
            </div>

            <div>
              <label className="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1">Event JSON Payload</label>
              <textarea
                value={payload}
                onChange={(e) => setPayload(e.target.value)}
                rows={5}
                className="w-full px-3.5 py-2 rounded-xl bg-slate-900 border border-slate-800 text-emerald-400 font-mono text-xs focus:outline-none focus:border-indigo-500"
                required
              />
            </div>

            <button
              type="submit"
              disabled={loading}
              className="w-full py-3 bg-indigo-600 hover:bg-indigo-500 text-white font-bold rounded-xl shadow-lg shadow-indigo-600/30 transition-all text-sm flex items-center justify-center space-x-2"
            >
              <Send className="w-4 h-4" />
              <span>{loading ? 'Processing Event...' : 'Submit Event to Pipeline'}</span>
            </button>
          </form>
        </div>

        {/* Load Generator */}
        <div className="space-y-6">
          <div className="glass-card p-6 rounded-2xl">
            <h3 className="text-lg font-bold text-white mb-2">Streaming Generator</h3>
            <p className="text-xs text-slate-400 mb-4">Inject batch synthetic telemetry workloads to evaluate throughput and latencies.</p>
            
            <div className="space-y-3">
              {[10, 50, 100].map((num) => (
                <button
                  key={num}
                  onClick={() => handleBatchIngest(num)}
                  disabled={batchLoading}
                  className="w-full py-2.5 px-4 bg-slate-800 hover:bg-slate-700 border border-slate-700 text-slate-200 text-xs font-semibold rounded-xl transition-all flex items-center justify-between"
                >
                  <span>Inject {num} Benchmark Events</span>
                  <span className="text-indigo-400 font-mono text-xs">POST /batch</span>
                </button>
              ))}
            </div>
          </div>
        </div>
      </div>

      {/* Result Display */}
      {result && (
        <div className="glass-card p-6 rounded-2xl border-emerald-500/30 bg-emerald-500/5">
          <div className="flex items-center space-x-2 text-emerald-400 font-bold mb-3">
            <CheckCircle className="w-5 h-5" />
            <span>{result.batchSuccess ? 'Batch Processing Complete' : 'Event Successfully Ingested & Persisted'}</span>
          </div>

          <pre className="p-4 rounded-xl bg-slate-950 border border-slate-800 text-xs font-mono text-slate-300 overflow-x-auto">
            {JSON.stringify(result, null, 2)}
          </pre>
        </div>
      )}

      {error && (
        <div className="glass-card p-6 rounded-2xl border-rose-500/30 bg-rose-500/5 flex items-start space-x-3 text-rose-300 text-sm">
          <AlertTriangle className="w-5 h-5 text-rose-400 shrink-0 mt-0.5" />
          <div>
            <strong className="block font-bold mb-1">Ingestion Error</strong>
            <span>{error}</span>
          </div>
        </div>
      )}
    </div>
  );
}
