import React from 'react';
import { ArrowRight, Database, Cloud, Zap, Server, ShieldCheck, HardDrive } from 'lucide-react';

export default function PipelineVisualizerPage() {
  const stages = [
    {
      id: 1,
      title: '1. Event Producer / Ingest',
      type: 'React / Spring Boot REST',
      desc: 'Ingests JSON telemetry events, generates unique correlation_id, validates payload schema, and enforces idempotency rules.',
      icon: Server,
      color: 'border-sky-500/40 text-sky-400 bg-sky-500/10'
    },
    {
      id: 2,
      title: '2. SQS Queue Buffer',
      type: 'Amazon SQS + DLQ',
      desc: 'Buffers incoming high-throughput event spikes asynchronously. Provides dead-letter retry safety and visibility timeout handling.',
      icon: Zap,
      color: 'border-amber-500/40 text-amber-400 bg-amber-500/10'
    },
    {
      id: 3,
      title: '3. Serverless Processing',
      type: 'AWS Lambda Node.js',
      desc: 'Event-driven function triggered by SQS events. Executes schema validation, payload enrichment, and telemetry timing.',
      icon: Cloud,
      color: 'border-indigo-500/40 text-indigo-400 bg-indigo-500/10'
    },
    {
      id: 4,
      title: '4. Object Storage',
      type: 'Amazon S3 Bucket',
      desc: 'Persists raw payloads under events/raw/YYYY/MM/DD/{eventId}.json and enriched payloads under events/processed/.',
      icon: HardDrive,
      color: 'border-purple-500/40 text-purple-400 bg-purple-500/10'
    },
    {
      id: 5,
      title: '5. Relational Persistence',
      type: 'MySQL Database',
      desc: 'Stores final processing state, timestamps, S3 URIs, and telemetry logs in indexed relational tables (MYSQL80).',
      icon: Database,
      color: 'border-emerald-500/40 text-emerald-400 bg-emerald-500/10'
    },
    {
      id: 6,
      title: '6. Live Analytics',
      type: 'Dashboard & KPI Engine',
      desc: 'Aggregates real-time throughput, p95 latency, error rate, and baseline comparison matrices directly from MySQL.',
      icon: ShieldCheck,
      color: 'border-teal-500/40 text-teal-400 bg-teal-500/10'
    }
  ];

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-2xl font-bold text-white">Event Lineage & Architecture Visualizer</h2>
        <p className="text-sm text-slate-400">Interactive stage-by-stage data flow visualization for CLOUD-09 Serverless Data Pipeline</p>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        {stages.map((stage) => {
          const Icon = stage.icon;
          return (
            <div key={stage.id} className="glass-card p-6 rounded-2xl relative flex flex-col justify-between hover:border-slate-700 transition-all">
              <div>
                <div className="flex items-center justify-between mb-4">
                  <div className={`p-3 rounded-xl border ${stage.color}`}>
                    <Icon className="w-6 h-6" />
                  </div>
                  <span className="text-xs font-mono font-bold text-slate-500 bg-slate-900 px-2.5 py-1 rounded-md border border-slate-800">
                    STAGE 0{stage.id}
                  </span>
                </div>

                <h3 className="text-lg font-bold text-white mb-1">{stage.title}</h3>
                <span className="inline-block text-xs font-semibold text-indigo-400 mb-3">{stage.type}</span>
                <p className="text-xs text-slate-400 leading-relaxed">{stage.desc}</p>
              </div>

              <div className="mt-6 pt-4 border-t border-slate-800/80 flex items-center justify-between text-xs text-slate-500">
                <span>Contract Verified</span>
                <ArrowRight className="w-4 h-4 text-indigo-400" />
              </div>
            </div>
          );
        })}
      </div>

      {/* Contract Verification Banner */}
      <div className="glass-card p-6 rounded-2xl bg-indigo-950/20 border-indigo-500/30">
        <h4 className="text-sm font-bold text-indigo-300 uppercase tracking-wider mb-2">Architectural Guarantee</h4>
        <p className="text-xs text-slate-300 leading-relaxed">
          Every event submitted through the application progresses sequentially through this lineage with <strong>full correlation ID tracking</strong>. If an exception occurs at any point, the event transitions to <code>FAILED</code> state in MySQL and gets routed to the SQS Dead-Letter Queue (DLQ) for safe replay without duplicate state loss.
        </p>
      </div>
    </div>
  );
}
