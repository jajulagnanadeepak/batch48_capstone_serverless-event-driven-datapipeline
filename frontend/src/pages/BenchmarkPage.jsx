import React, { useEffect, useState } from 'react';
import { api } from '../services/api';
import { BarChart3, CheckCircle2, AlertCircle, RefreshCw } from 'lucide-react';

export default function BenchmarkPage() {
  const [kpis, setKpis] = useState([]);
  const [loading, setLoading] = useState(true);

  const fetchKpis = async () => {
    setLoading(true);
    try {
      const data = await api.getKpiComparisons();
      setKpis(data);
    } catch (err) {
      console.error('Failed to fetch KPI comparisons:', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchKpis();
  }, []);

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h2 className="text-2xl font-bold text-white">O2 Reference vs O3 Serverless KPI Matrix</h2>
          <p className="text-sm text-slate-400">Formal capstone charter benchmark comparing Always-On Baseline against Serverless Event Pipeline</p>
        </div>
        <button
          onClick={fetchKpis}
          className="flex items-center space-x-2 px-4 py-2 bg-slate-800 hover:bg-slate-700 text-slate-200 text-xs font-semibold rounded-lg border border-slate-700 transition-colors w-fit"
        >
          <RefreshCw className={`w-3.5 h-3.5 ${loading ? 'animate-spin' : ''}`} />
          <span>Recalculate Benchmarks</span>
        </button>
      </div>

      <div className="glass-card rounded-2xl overflow-hidden border border-slate-800">
        <div className="overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead className="bg-slate-900/90 text-slate-400 font-semibold border-b border-slate-800 uppercase tracking-wider">
              <tr>
                <th className="p-4">KPI ID</th>
                <th className="p-4">Measure Target</th>
                <th className="p-4">O2 Baseline Value</th>
                <th className="p-4">O3 Serverless Value</th>
                <th className="p-4">Unit</th>
                <th className="p-4">Pass Target Rule</th>
                <th className="p-4 text-center">Status Result</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800/60 font-mono text-slate-300">
              {kpis.map((kpi) => (
                <tr key={kpi.id} className="hover:bg-slate-800/40 transition-colors">
                  <td className="p-4 font-bold text-indigo-400">{kpi.id}</td>
                  <td className="p-4 font-sans text-white font-medium">{kpi.measure}</td>
                  <td className="p-4 text-slate-400">{kpi.baselineValue}</td>
                  <td className="p-4 font-bold text-emerald-400">{kpi.serverlessValue}</td>
                  <td className="p-4 text-slate-400">{kpi.unit}</td>
                  <td className="p-4 text-slate-400 font-sans">{kpi.targetRule}</td>
                  <td className="p-4 text-center">
                    <span className={`px-2.5 py-1 rounded-md text-[11px] font-sans font-bold inline-flex items-center space-x-1 ${
                      kpi.passed
                        ? 'bg-emerald-500/20 text-emerald-300 border border-emerald-500/30'
                        : 'bg-amber-500/20 text-amber-300 border border-amber-500/30'
                    }`}>
                      {kpi.passed ? <CheckCircle2 className="w-3.5 h-3.5 mr-1" /> : <AlertCircle className="w-3.5 h-3.5 mr-1" />}
                      <span>{kpi.statusText}</span>
                    </span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
