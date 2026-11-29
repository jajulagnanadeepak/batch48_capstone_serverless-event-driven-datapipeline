import React from 'react';
import { Activity, Database, ShieldCheck, Layers, Cpu } from 'lucide-react';

export default function Navbar({ activeTab, setActiveTab }) {
  return (
    <header className="glass-nav sticky top-0 z-50 px-6 py-4 border-b border-slate-800/80">
      <div className="max-w-7xl mx-auto flex items-center justify-between">
        {/* Simple Clean Heading */}
        <h1 className="text-2xl font-extrabold tracking-tight text-white">
          Serverless Event-Driven Data Platform
        </h1>
      </div>

      {/* Navigation Tabs (Unchanged) */}
      <div className="max-w-7xl mx-auto mt-4 pt-3 border-t border-slate-900/80 flex items-center space-x-1.5 overflow-x-auto no-scrollbar">
        {[
          { id: 'dashboard', label: 'Telemetry Dashboard', icon: Activity },
          { id: 'submission', label: 'Data Ingestion & Generator', icon: Layers },
          { id: 'visualizer', label: 'Pipeline Lineage', icon: Cpu },
          { id: 'records', label: 'MySQL Event Records', icon: Database },
          { id: 'benchmark', label: 'O2 vs O3 KPI Matrix', icon: ShieldCheck },
          { id: 'negative-tests', label: 'Negative Test Suite', icon: Activity }
        ].map((tab) => {
          const Icon = tab.icon;
          const isActive = activeTab === tab.id;
          return (
            <button
              key={tab.id}
              onClick={() => setActiveTab(tab.id)}
              className={`flex items-center space-x-2 px-4 py-2 rounded-xl text-xs font-bold transition-all duration-200 whitespace-nowrap ${
                isActive
                  ? 'bg-gradient-to-r from-indigo-600 to-indigo-500 text-white shadow-lg shadow-indigo-500/25 glow-pill scale-[1.02]'
                  : 'text-slate-400 hover:text-white hover:bg-slate-800/60'
              }`}
            >
              <Icon className={`w-3.5 h-3.5 ${isActive ? 'text-white' : 'text-slate-400'}`} />
              <span>{tab.label}</span>
            </button>
          );
        })}
      </div>
    </header>
  );
}
