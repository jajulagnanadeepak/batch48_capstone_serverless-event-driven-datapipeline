import React, { useEffect, useState } from 'react';
import Navbar from './components/Navbar';
import DashboardPage from './pages/DashboardPage';
import EventSubmissionPage from './pages/EventSubmissionPage';
import PipelineVisualizerPage from './pages/PipelineVisualizerPage';
import RecordsPage from './pages/RecordsPage';
import BenchmarkPage from './pages/BenchmarkPage';
import NegativeTestsPage from './pages/NegativeTestsPage';
import { api } from './services/api';

export default function App() {
  const [activeTab, setActiveTab] = useState('dashboard');
  const [health, setHealth] = useState(null);

  const checkHealth = async () => {
    try {
      const data = await api.getHealth();
      setHealth(data);
    } catch (err) {
      setHealth({ status: 'DOWN', mysqlConnected: false, awsConfigured: false });
    }
  };

  useEffect(() => {
    checkHealth();
    const interval = setInterval(checkHealth, 10000);
    return () => clearInterval(interval);
  }, []);

  return (
    <div className="min-h-screen bg-[#0b0f19] text-slate-100 flex flex-col font-sans">
      <Navbar
        activeTab={activeTab}
        setActiveTab={setActiveTab}
        health={health}
        onRefreshHealth={checkHealth}
      />

      <main className="flex-1 max-w-7xl w-full mx-auto p-6">
        {activeTab === 'dashboard' && <DashboardPage />}
        {activeTab === 'submission' && <EventSubmissionPage />}
        {activeTab === 'visualizer' && <PipelineVisualizerPage />}
        {activeTab === 'records' && <RecordsPage />}
        {activeTab === 'benchmark' && <BenchmarkPage />}
        {activeTab === 'negative-tests' && <NegativeTestsPage />}
      </main>

      <footer className="border-t border-slate-900 py-6 text-center text-xs text-slate-500">
        <p>KL University Capstone Project CLOUD-09 • Serverless Event-Driven Data Pipeline</p>
      </footer>
    </div>
  );
}
