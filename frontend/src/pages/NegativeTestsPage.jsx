import React, { useEffect, useState } from 'react';
import { api } from '../services/api';
import { ShieldAlert, Play, CheckCircle2, FileText, Clock } from 'lucide-react';

export default function NegativeTestsPage() {
  const [history, setHistory] = useState([]);
  const [runningId, setRunningId] = useState(null);

  const testDefinitions = [
    { id: 'NT-1', title: 'Cold-Start Latency & Safe Replay', desc: 'Injects cold-start container delay; verifies correlation ID idempotency constraint before database state commit.' },
    { id: 'NT-2', title: 'Vendor Lock-in Degraded Mode', desc: 'Simulates cloud queue API timeout; verifies local MySQL fallback buffer prevents data loss.' },
    { id: 'NT-3', title: 'Cost Surprises at Scale', desc: 'Simulates 5,000 req/sec burst; verifies SQS concurrency limits prevent AWS billing surprises.' },
    { id: 'NT-4', title: 'Data Quality Partition Isolation', desc: 'Injects corrupted JSON schema; verifies malformed events route to DLQ without skewing global analytics.' },
    { id: 'NT-5', title: 'Access Control & Security', desc: 'Attempts unauthorized evidence access; verifies S3 policy blocks access and enforces KMS encryption.' },
  ];

  const fetchHistory = async () => {
    try {
      const data = await api.getNegativeTestHistory();
      setHistory(data);
    } catch (err) {
      console.error('Failed to fetch test history:', err);
    }
  };

  useEffect(() => {
    fetchHistory();
  }, []);

  const handleRunTest = async (testId) => {
    setRunningId(testId);
    try {
      await api.runNegativeTest(testId);
      await fetchHistory();
    } catch (err) {
      alert('Test execution failed: ' + (err.message || 'Error'));
    } finally {
      setRunningId(null);
    }
  };

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-2xl font-bold text-white">Negative Test & Fault-Injection Suite</h2>
        <p className="text-sm text-slate-400">Mandatory capstone charter negative scenarios (NT-1 to NT-5) to verify safe degradation & recovery</p>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        {testDefinitions.map((def) => (
          <div key={def.id} className="glass-card p-6 rounded-2xl flex flex-col justify-between space-y-4">
            <div>
              <div className="flex items-center justify-between mb-2">
                <span className="text-xs font-mono font-bold text-rose-400 bg-rose-500/10 px-2.5 py-1 rounded-md border border-rose-500/20">
                  {def.id}
                </span>
                <ShieldAlert className="w-5 h-5 text-slate-500" />
              </div>
              <h3 className="text-base font-bold text-white mt-2">{def.title}</h3>
              <p className="text-xs text-slate-400 mt-2 leading-relaxed">{def.desc}</p>
            </div>

            <button
              onClick={() => handleRunTest(def.id)}
              disabled={runningId === def.id}
              className="w-full py-2.5 bg-rose-600/30 hover:bg-rose-600/50 text-rose-300 font-bold rounded-xl text-xs border border-rose-500/30 transition-all flex items-center justify-center space-x-2"
            >
              <Play className={`w-3.5 h-3.5 ${runningId === def.id ? 'animate-spin' : ''}`} />
              <span>{runningId === def.id ? 'Running Campaign...' : 'Execute Fault Scenario'}</span>
            </button>
          </div>
        ))}
      </div>

      {/* Execution Log Trace */}
      <div className="glass-card p-6 rounded-2xl space-y-4">
        <h3 className="text-lg font-bold text-white flex items-center space-x-2">
          <FileText className="w-5 h-5 text-indigo-400" />
          <span>Negative Test Execution History & Recovery Evidence</span>
        </h3>

        {history.length === 0 ? (
          <p className="text-xs text-slate-500">No negative test campaigns executed yet. Click "Execute Fault Scenario" above to run tests.</p>
        ) : (
          <div className="space-y-4">
            {history.map((run) => (
              <div key={run.id} className="p-4 rounded-xl bg-slate-900/80 border border-slate-800 space-y-2">
                <div className="flex items-center justify-between text-xs">
                  <div className="flex items-center space-x-2">
                    <span className="font-mono font-bold text-rose-400">{run.testId}</span>
                    <span className="font-bold text-white">{run.title}</span>
                  </div>
                  <span className="text-emerald-400 font-bold flex items-center space-x-1">
                    <CheckCircle2 className="w-3.5 h-3.5" />
                    <span>PASSED ({run.recoveryTimeMs} ms)</span>
                  </span>
                </div>

                <p className="text-xs text-slate-400"><strong className="text-slate-300">Observed Result:</strong> {run.observedResult}</p>
                <p className="text-xs text-slate-400"><strong className="text-slate-300">Residual Risk:</strong> {run.residualRisk}</p>

                <pre className="p-3 bg-slate-950 rounded-lg text-[11px] font-mono text-indigo-300 border border-slate-800 overflow-x-auto">
                  {run.logs}
                </pre>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
