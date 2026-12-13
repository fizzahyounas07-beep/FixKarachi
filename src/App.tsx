import React, { useState } from 'react';
import { Shield, AlertTriangle, CheckCircle, MapPin, Plus, Search, RotateCcw, Camera, ArrowRight, Activity, Award } from 'lucide-react';

interface Complaint {
  id: number;
  citizenName: string;
  area: string;
  category: string;
  description: string;
  beforeImage: string;
  afterImage?: string;
  urgencyScore: number;
  priorityLevel: 'CRITICAL' | 'HIGH' | 'MEDIUM' | 'LOW';
  aiSummary: string;
  status: 'ACTIVE' | 'SOLVED';
  solverName?: string;
  createdAt: string;
}

const INITIAL_COMPLAINTS: Complaint[] = [
  {
    id: 1,
    citizenName: "Tariq Jamil",
    area: "Saddar",
    category: "Open Manhole / Sewerage",
    description: "Deep uncovered sewerage manhole near Empress Market posing extreme danger to pedestrians and motorbikes.",
    beforeImage: "https://images.unsplash.com/photo-1584467735811-6286ca33523f?auto=format&fit=crop&w=600&q=80",
    urgencyScore: 10,
    priorityLevel: "CRITICAL",
    aiSummary: "Severe safety hazard in high-traffic commercial zone. Urgent municipal intervention required.",
    status: "ACTIVE",
    createdAt: "2026-12-04"
  },
  {
    id: 2,
    citizenName: "Ayesha Khan",
    area: "Gulshan-e-Iqbal",
    category: "Garbage & Dumping",
    description: "Massive garbage pile blocking sidewalk near Block 4 park for over a week with foul odor.",
    beforeImage: "https://images.unsplash.com/photo-1530587191325-3db32d826c18?auto=format&fit=crop&w=600&q=80",
    urgencyScore: 8,
    priorityLevel: "HIGH",
    aiSummary: "Biohazard risk and street blockage near residential park.",
    status: "ACTIVE",
    createdAt: "2026-12-03"
  },
  {
    id: 3,
    citizenName: "Farhan Ahmed",
    area: "Clifton",
    category: "Broken Road / Pothole",
    description: "Large crater-sized pothole on main Clifton road causing frequent vehicle axle damage.",
    beforeImage: "https://images.unsplash.com/photo-1515260268569-9271009adfdb?auto=format&fit=crop&w=600&q=80",
    urgencyScore: 7,
    priorityLevel: "HIGH",
    aiSummary: "Major traffic obstruction and vehicular damage hazard on arterial road.",
    status: "ACTIVE",
    createdAt: "2026-12-03"
  },
  {
    id: 4,
    citizenName: "Zainab Bibi",
    area: "North Nazimabad",
    category: "Streetlight / Electric Hazard",
    description: "Sparkling exposed electrical wires hanging from electric pole during monsoon drizzle.",
    beforeImage: "https://images.unsplash.com/photo-1473341304170-971dccb5ac1e?auto=format&fit=crop&w=600&q=80",
    urgencyScore: 9,
    priorityLevel: "CRITICAL",
    aiSummary: "Immediate electrocution hazard for citizens and school children.",
    status: "ACTIVE",
    createdAt: "2026-12-04"
  },
  {
    id: 5,
    citizenName: "Kamran Akmal",
    area: "DHA Phase 5",
    category: "Water Leakage",
    description: "Burst pipeline wasting thousands of gallons of fresh water daily near 26th Street.",
    beforeImage: "https://images.unsplash.com/photo-1541888946425-d0fbb18f86f7?auto=format&fit=crop&w=600&q=80",
    afterImage: "https://images.unsplash.com/photo-1584467735811-6286ca33523f?auto=format&fit=crop&w=600&q=80",
    urgencyScore: 6,
    priorityLevel: "MEDIUM",
    aiSummary: "Significant water wastage and road erosion risk.",
    status: "SOLVED",
    solverName: "K-Water Civic Crew",
    createdAt: "2026-12-01"
  },
  {
    id: 6,
    citizenName: "Dr. Nida",
    area: "PECHS",
    category: "Garbage & Dumping",
    description: "Overflowing dumpster near Baloch Colony bridge cleared and disinfected.",
    beforeImage: "https://images.unsplash.com/photo-1530587191325-3db32d826c18?auto=format&fit=crop&w=600&q=80",
    afterImage: "https://images.unsplash.com/photo-1515260268569-9271009adfdb?auto=format&fit=crop&w=600&q=80",
    urgencyScore: 5,
    priorityLevel: "MEDIUM",
    aiSummary: "Resolved civic nuisance and garbage clearance.",
    status: "SOLVED",
    solverName: "Al-Khidmat Welfare Team",
    createdAt: "2026-11-28"
  }
];

export default function App() {
  const [activeTab, setActiveTab] = useState<'HOME' | 'MAP' | 'REPORT' | 'ACTIVE' | 'SOLVED'>('HOME');
  const [complaints, setComplaints] = useState<Complaint[]>(INITIAL_COMPLAINTS);
  const [actionStack, setActionStack] = useState<Complaint[]>([]);
  const [searchId, setSearchId] = useState('');
  const [selectedCategoryFilter, setSelectedCategoryFilter] = useState('All');
  const [mapCategoryFilter, setMapCategoryFilter] = useState('All');
  const [showWelfareGraph, setShowWelfareGraph] = useState(false);
  const [selectedPin, setSelectedPin] = useState<Complaint | null>(null);

  // Report Form state
  const [formName, setFormName] = useState('Anonymous Karachiite');
  const [formArea, setFormArea] = useState('Clifton');
  const [formCategory, setFormCategory] = useState('Garbage & Dumping');
  const [formDesc, setFormDesc] = useState('');

  // Solve Modal state
  const [solvingId, setSolvingId] = useState<number | null>(null);
  const [solverNameInput, setSolverNameInput] = useState('Al-Khidmat Volunteer Team');

  const handleReportSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!formDesc.trim()) return;

    // AI Triage simulation
    let score = 5;
    let priority: 'CRITICAL' | 'HIGH' | 'MEDIUM' | 'LOW' = 'MEDIUM';
    let summary = 'Standard civic infrastructure maintenance required.';

    const lower = (formCategory + ' ' + formDesc).toLowerCase();
    if (lower.includes('manhole') || lower.includes('electric') || lower.includes('danger') || lower.includes('wire')) {
      score = 9;
      priority = 'CRITICAL';
      summary = 'High safety hazard posing immediate physical threat to citizens. Urgent municipal dispatch required.';
    } else if (lower.includes('garbage') || lower.includes('dump') || lower.includes('sewage')) {
      score = 8;
      priority = 'HIGH';
      summary = 'Significant sanitation and public health hazard affecting neighborhood cleanliness.';
    } else if (lower.includes('pothole') || lower.includes('crater') || lower.includes('road')) {
      score = 7;
      priority = 'HIGH';
      summary = 'Major vehicular traffic impediment and accident risk on local roadway.';
    }

    const newComplaint: Complaint = {
      id: complaints.length + 101,
      citizenName: formName || 'Anonymous Karachiite',
      area: formArea,
      category: formCategory,
      description: formDesc,
      beforeImage: 'https://images.unsplash.com/photo-1584467735811-6286ca33523f?auto=format&fit=crop&w=600&q=80',
      urgencyScore: score,
      priorityLevel: priority,
      aiSummary: summary,
      status: 'ACTIVE',
      createdAt: new Date().toISOString().split('T')[0]
    };

    setComplaints([newComplaint, ...complaints]);
    setFormDesc('');
    setActiveTab('ACTIVE');
  };

  const handleMarkSolved = (id: number) => {
    setComplaints(complaints.map(c => {
      if (c.id === id) {
        const solved = {
          ...c,
          status: 'SOLVED' as const,
          solverName: solverNameInput || 'Karachi Civic Volunteer',
          afterImage: 'https://images.unsplash.com/photo-1515260268569-9271009adfdb?auto=format&fit=crop&w=600&q=80'
        };
        setActionStack([solved, ...actionStack]);
        return solved;
      }
      return c;
    }));
    setSolvingId(null);
    setSelectedPin(null);
  };

  const handleUndoSolve = () => {
    if (actionStack.length === 0) return;
    const lastSolved = actionStack[0];
    setComplaints(complaints.map(c => c.id === lastSolved.id ? { ...c, status: 'ACTIVE', solverName: undefined, afterImage: undefined } : c));
    setActionStack(actionStack.slice(1));
  };

  const activeList = complaints.filter(c => c.status === 'ACTIVE').sort((a, b) => b.urgencyScore - a.urgencyScore);
  const solvedList = complaints.filter(c => c.status === 'SOLVED');

  return (
    <div className="min-h-screen bg-slate-50 text-slate-900 font-sans flex flex-col">
      {/* Top Navigation Bar */}
      <header className="h-16 bg-white border-b border-slate-200 px-6 flex items-center justify-between sticky top-0 z-50">
        <div className="flex items-center gap-3 cursor-pointer" onClick={() => setActiveTab('HOME')}>
          <div className="w-10 h-10 rounded-full bg-amber-400 flex items-center justify-center font-bold text-slate-900 text-lg shadow-sm">
            FK
          </div>
          <span className="text-xl font-bold tracking-tight text-slate-900">
            Fix<span className="text-amber-500">Karachi</span>
          </span>
        </div>

        <nav className="hidden md:flex items-center gap-8 text-sm font-medium text-slate-600">
          <button onClick={() => setActiveTab('HOME')} className={`transition-colors ${activeTab === 'HOME' ? 'text-slate-900 font-semibold' : 'hover:text-slate-900'}`}>About & Home</button>
          <button onClick={() => setActiveTab('MAP')} className={`transition-colors ${activeTab === 'MAP' ? 'text-slate-900 font-semibold' : 'hover:text-slate-900'}`}>Live Map</button>
          <button onClick={() => setActiveTab('ACTIVE')} className={`transition-colors ${activeTab === 'ACTIVE' ? 'text-slate-900 font-semibold' : 'hover:text-slate-900'}`}>Active Complaints ({activeList.length})</button>
          <button onClick={() => setActiveTab('SOLVED')} className={`transition-colors ${activeTab === 'SOLVED' ? 'text-slate-900 font-semibold' : 'hover:text-slate-900'}`}>Solved Gallery ({solvedList.length})</button>
        </nav>

        <div>
          <button
            onClick={() => setActiveTab('REPORT')}
            className="px-4 py-2 bg-amber-400 hover:bg-amber-500 text-slate-900 font-bold rounded-lg text-sm shadow-sm transition-colors flex items-center gap-2 cursor-pointer"
          >
            <Plus className="w-4 h-4" /> Report a Problem
          </button>
        </div>
      </header>

      {/* Main Content Area */}
      <main className="flex-1 flex flex-col">
        {/* VIEW 1: ABOUT & HOME */}
        {activeTab === 'HOME' && (
          <div className="flex-1 flex flex-col">
            {/* Hero Section */}
            <div className="relative bg-slate-900 text-white py-24 px-6 overflow-hidden flex flex-col items-center justify-center text-center" style={{ minHeight: '480px' }}>
              <div className="absolute inset-0 opacity-45 bg-cover bg-center" style={{ backgroundImage: `url('https://images.unsplash.com/photo-1578632767115-351597cf2477?auto=format&fit=crop&w=1600&q=80')` }}></div>
              <div className="absolute inset-0 bg-gradient-to-t from-slate-950 via-slate-900/70 to-transparent"></div>

              <div className="relative z-10 max-w-3xl mx-auto flex flex-col items-center">
                <h1 className="text-4xl md:text-5xl font-extrabold tracking-tight text-white mb-2">
                  See a problem. Report it.
                </h1>
                <h2 className="text-4xl md:text-5xl font-extrabold tracking-tight text-amber-400 mb-6">
                  Track what happens.
                </h2>
                <p className="text-slate-300 text-base md:text-lg mb-8 leading-relaxed max-w-2xl">
                  Report potholes, garbage heaps, broken streetlights, open manholes and other civic problems in Karachi with photo proof. Citizens, welfare NGOs, and authorities resolve them transparently.
                </p>
                <div className="flex flex-wrap items-center justify-center gap-4">
                  <button
                    onClick={() => setActiveTab('REPORT')}
                    className="px-6 py-3.5 bg-amber-400 hover:bg-amber-500 text-slate-900 font-bold rounded-xl shadow-lg transition-all flex items-center gap-2 text-base cursor-pointer"
                  >
                    Report a Problem <ArrowRight className="w-5 h-5" />
                  </button>
                  <button
                    onClick={() => setActiveTab('MAP')}
                    className="px-6 py-3.5 bg-white/10 hover:bg-white/20 text-white font-semibold rounded-xl border border-white/30 backdrop-blur-md transition-all text-base cursor-pointer"
                  >
                    Explore Live Map
                  </button>
                </div>
              </div>
            </div>

            {/* Live Counters */}
            <div className="bg-slate-100 py-10 px-6">
              <div className="max-w-6xl mx-auto grid grid-cols-1 md:grid-cols-3 gap-6">
                <div className="bg-white p-6 rounded-2xl border border-slate-200 shadow-sm text-center">
                  <div className="text-4xl font-extrabold text-blue-600 mb-1">{complaints.length}</div>
                  <div className="text-sm text-slate-500 font-medium">reports filed across Karachi</div>
                </div>
                <div className="bg-white p-6 rounded-2xl border border-slate-200 shadow-sm text-center">
                  <div className="text-4xl font-extrabold text-emerald-600 mb-1">{solvedList.length}</div>
                  <div className="text-sm text-slate-500 font-medium">verified resolved with photo proof</div>
                </div>
                <div className="bg-white p-6 rounded-2xl border border-slate-200 shadow-sm text-center">
                  <div className="text-4xl font-extrabold text-rose-600 mb-1">{activeList.length}</div>
                  <div className="text-sm text-slate-500 font-medium">active issues awaiting municipal action</div>
                </div>
              </div>
            </div>

            {/* How It Works */}
            <div className="py-20 px-6 max-w-6xl mx-auto w-full">
              <h3 className="text-2xl font-bold text-center text-slate-900 mb-12">How FixKarachi Works</h3>
              <div className="grid grid-cols-1 md:grid-cols-3 gap-8">
                <div className="bg-white p-8 rounded-2xl border border-slate-200 shadow-sm">
                  <div className="w-12 h-12 rounded-xl bg-amber-100 text-amber-700 flex items-center justify-center font-bold text-xl mb-6">1</div>
                  <h4 className="text-lg font-bold text-slate-900 mb-3">Snap & Report</h4>
                  <p className="text-slate-600 text-sm leading-relaxed">Upload a photo of garbage, broken roads, or open manholes in your Karachi neighborhood with area & description.</p>
                </div>
                <div className="bg-white p-8 rounded-2xl border border-slate-200 shadow-sm">
                  <div className="w-12 h-12 rounded-xl bg-blue-100 text-blue-700 flex items-center justify-center font-bold text-xl mb-6">2</div>
                  <h4 className="text-lg font-bold text-slate-900 mb-3">AI Urgency Triage</h4>
                  <p className="text-slate-600 text-sm leading-relaxed">Gemini AI evaluates hazard severity (1-10) and places critical safety threats at the top of our Priority Queue.</p>
                </div>
                <div className="bg-white p-8 rounded-2xl border border-slate-200 shadow-sm">
                  <div className="w-12 h-12 rounded-xl bg-emerald-100 text-emerald-700 flex items-center justify-center font-bold text-xl mb-6">3</div>
                  <h4 className="text-lg font-bold text-slate-900 mb-3">Solve & Verify</h4>
                  <p className="text-slate-600 text-sm leading-relaxed">Any citizen, welfare NGO, or civic team resolves the issue and uploads an 'After' photo to verify completion.</p>
                </div>
              </div>
            </div>
          </div>
        )}

        {/* VIEW 2: INTERACTIVE LIVE KARACHI MAP */}
        {activeTab === 'MAP' && (
          <div className="flex-1 flex flex-col md:flex-row">
            <div className="flex-1 flex flex-col">
              {/* Map Filter Bar */}
              <div className="bg-white border-b border-slate-200 px-6 py-3 flex flex-wrap items-center gap-3">
                <span className="text-sm font-semibold text-slate-700">Category:</span>
                {['All', 'Garbage & Dumping', 'Open Manhole / Sewerage', 'Broken Road / Pothole', 'Streetlight / Electric Hazard', 'Water Leakage'].map(cat => (
                  <button
                    key={cat}
                    onClick={() => setMapCategoryFilter(cat)}
                    className={`px-3 py-1.5 text-xs font-medium rounded-lg transition-colors ${mapCategoryFilter === cat ? 'bg-amber-400 text-slate-900 font-bold' : 'bg-slate-100 text-slate-600 hover:bg-slate-200'}`}
                  >
                    {cat}
                  </button>
                ))}
                <label className="flex items-center gap-2 ml-auto text-xs font-semibold text-slate-700 cursor-pointer">
                  <input type="checkbox" checked={showWelfareGraph} onChange={e => setShowWelfareGraph(e.target.checked)} className="rounded text-amber-500" />
                  Show Welfare Dispatch Graph (Dijkstra)
                </label>
              </div>

              {/* Karachi Map Canvas Simulator */}
              <div className="flex-1 bg-sky-50 relative p-8 flex items-center justify-center overflow-hidden" style={{ minHeight: '520px' }}>
                <div className="absolute inset-4 bg-slate-50 border-2 border-sky-200 rounded-3xl shadow-inner flex flex-col items-center justify-center relative overflow-hidden">
                  {/* Decorative Map Grid & Roads */}
                  <div className="absolute inset-0 opacity-10 bg-[radial-gradient(#0f172a_1px,transparent_1px)] [background-size:24px_24px]"></div>
                  
                  <div className="absolute font-bold text-slate-400 text-sm tracking-widest uppercase top-6 left-8">Arabian Sea / Keamari Harbour</div>
                  <div className="absolute font-bold text-slate-300 text-xl tracking-wider bottom-8 right-12">Karachi Metropolitan Area</div>

                  {/* Simulated Map Area Nodes */}
                  <div className="grid grid-cols-3 gap-16 relative z-10 p-12">
                    {['Saddar', 'Clifton', 'DHA', 'PECHS', 'Gulshan-e-Iqbal', 'North Nazimabad'].map(area => {
                      const areaComplaints = activeList.filter(c => c.area === area && (mapCategoryFilter === 'All' || c.category === mapCategoryFilter));
                      return (
                        <div
                          key={area}
                          onClick={() => {
                            if (areaComplaints.length > 0) setSelectedPin(areaComplaints[0]);
                          }}
                          className={`bg-white/90 backdrop-blur-md p-4 rounded-2xl border ${areaComplaints.length > 0 ? 'border-amber-400 shadow-md cursor-pointer hover:scale-105' : 'border-slate-200 opacity-60'} transition-all flex flex-col items-center text-center`}
                        >
                          <div className="flex items-center gap-1.5 text-xs font-bold text-slate-800 mb-1">
                            <MapPin className="w-3.5 h-3.5 text-amber-500" /> {area}
                          </div>
                          <div className="text-xs text-slate-500">
                            {areaComplaints.length} active issue{areaComplaints.length !== 1 ? 's' : ''}
                          </div>
                          {areaComplaints.length > 0 && (
                            <div className="mt-2 flex gap-1">
                              {areaComplaints.map(c => (
                                <span key={c.id} className="w-3 h-3 rounded-full bg-rose-500 inline-block" title={`ID #${c.id}: ${c.category}`}></span>
                              ))}
                            </div>
                          )}
                        </div>
                      );
                    })}
                  </div>
                </div>
              </div>
            </div>

            {/* Right Inspector Drawer */}
            <div className="w-full md:w-96 bg-white border-l border-slate-200 p-6 flex flex-col">
              <h3 className="text-lg font-bold text-slate-900 mb-4">Complaint Inspector</h3>
              {selectedPin ? (
                <div className="flex-1 flex flex-col gap-4">
                  <div>
                    <span className="text-xs font-bold uppercase tracking-wider text-rose-600 bg-rose-50 px-2 py-0.5 rounded-md">
                      {selectedPin.priorityLevel} (Urgency: {selectedPin.urgencyScore}/10)
                    </span>
                    <h4 className="text-base font-bold text-slate-900 mt-2">{selectedPin.category}</h4>
                    <p className="text-xs text-slate-500">{selectedPin.area} · ID #{selectedPin.id}</p>
                  </div>

                  <img src={selectedPin.beforeImage} alt="Problem" className="w-full h-44 object-cover rounded-xl border border-slate-200" />

                  <p className="text-sm text-slate-700 leading-relaxed">{selectedPin.description}</p>

                  <div className="bg-slate-50 p-3 rounded-xl border border-slate-200 text-xs text-slate-600">
                    <strong>AI Triage:</strong> {selectedPin.aiSummary}
                  </div>

                  <button
                    onClick={() => setSolvingId(selectedPin.id)}
                    className="mt-auto w-full py-3 bg-emerald-600 hover:bg-emerald-700 text-white font-bold rounded-xl shadow-sm transition-colors text-sm cursor-pointer"
                  >
                    Mark as Solved
                  </button>
                </div>
              ) : (
                <div className="flex-1 flex flex-col items-center justify-center text-center text-slate-400 p-6">
                  <MapPin className="w-12 h-12 mb-3 stroke-1" />
                  <p className="text-sm">Click any map pin or area card to inspect active civic issues in Karachi.</p>
                </div>
              )}
            </div>
          </div>
        )}

        {/* VIEW 3: REPORT A PROBLEM */}
        {activeTab === 'REPORT' && (
          <div className="flex-1 py-12 px-6 flex items-center justify-center">
            <form onSubmit={handleReportSubmit} className="bg-white p-8 rounded-2xl border border-slate-200 shadow-sm max-w-lg w-full flex flex-col gap-5">
              <h2 className="text-2xl font-bold text-slate-900 text-center">Report a Karachi Civic Problem</h2>

              <div>
                <label className="block text-xs font-bold text-slate-700 mb-1">Your Name (Optional)</label>
                <input
                  type="text"
                  value={formName}
                  onChange={e => setFormName(e.target.value)}
                  className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-amber-400"
                />
              </div>

              <div>
                <label className="block text-xs font-bold text-slate-700 mb-1">Karachi Area / Neighborhood</label>
                <select
                  value={formArea}
                  onChange={e => setFormArea(e.target.value)}
                  className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-amber-400 bg-white"
                >
                  {['Clifton', 'DHA', 'Saddar', 'PECHS', 'Gulshan-e-Iqbal', 'North Nazimabad', 'Bahadurabad', 'Korangi', 'Gulzar-e-Hijri'].map(a => (
                    <option key={a} value={a}>{a}</option>
                  ))}
                </select>
              </div>

              <div>
                <label className="block text-xs font-bold text-slate-700 mb-1">Problem Category</label>
                <select
                  value={formCategory}
                  onChange={e => setFormCategory(e.target.value)}
                  className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-amber-400 bg-white"
                >
                  {['Garbage & Dumping', 'Open Manhole / Sewerage', 'Broken Road / Pothole', 'Streetlight / Electric Hazard', 'Water Leakage'].map(c => (
                    <option key={c} value={c}>{c}</option>
                  ))}
                </select>
              </div>

              <div>
                <label className="block text-xs font-bold text-slate-700 mb-1">Problem Description & Landmark</label>
                <textarea
                  rows={4}
                  value={formDesc}
                  onChange={e => setFormDesc(e.target.value)}
                  placeholder="Describe the problem in detail (e.g. open manhole near intersection)..."
                  className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-amber-400"
                  required
                ></textarea>
              </div>

              <div className="flex items-center gap-4">
                <div className="w-24 h-20 rounded-lg border border-slate-200 overflow-hidden bg-slate-100 flex items-center justify-center">
                  <Camera className="w-6 h-6 text-slate-400" />
                </div>
                <div className="flex-1">
                  <span className="text-xs font-semibold text-slate-700 block mb-1">Before Photo Proof</span>
                  <span className="text-xs text-slate-400">Default civic sample photo selected. You can upload custom JPG/PNG.</span>
                </div>
              </div>

              <button
                type="submit"
                className="w-full py-3.5 bg-slate-900 hover:bg-slate-800 text-white font-bold rounded-xl shadow-sm transition-colors text-sm cursor-pointer mt-2"
              >
                Submit Complaint & Run AI Triage
              </button>
            </form>
          </div>
        )}

        {/* VIEW 4: ACTIVE COMPLAINTS FEED */}
        {activeTab === 'ACTIVE' && (
          <div className="flex-1 flex flex-col">
            {/* Toolbar */}
            <div className="bg-white border-b border-slate-200 px-6 py-3 flex flex-wrap items-center gap-4">
              <span className="text-sm font-semibold text-slate-700">Category Filter:</span>
              {['All', 'Garbage & Dumping', 'Open Manhole / Sewerage', 'Broken Road / Pothole', 'Streetlight / Electric Hazard', 'Water Leakage'].map(cat => (
                <button
                  key={cat}
                  onClick={() => setSelectedCategoryFilter(cat)}
                  className={`px-3 py-1.5 text-xs font-medium rounded-lg transition-colors ${selectedCategoryFilter === cat ? 'bg-amber-400 text-slate-900 font-bold' : 'bg-slate-100 text-slate-600 hover:bg-slate-200'}`}
                >
                  {cat}
                </button>
              ))}

              <div className="ml-auto flex items-center gap-3">
                <div className="flex items-center gap-2 bg-slate-100 px-3 py-1.5 rounded-lg border border-slate-200">
                  <Search className="w-4 h-4 text-slate-400" />
                  <input
                    type="text"
                    placeholder="Search by ID..."
                    value={searchId}
                    onChange={e => setSearchId(e.target.value)}
                    className="bg-transparent text-xs focus:outline-none w-24"
                  />
                </div>

                <button
                  onClick={handleUndoSolve}
                  disabled={actionStack.length === 0}
                  className={`px-3 py-1.5 rounded-lg text-xs font-semibold flex items-center gap-1.5 transition-colors ${actionStack.length > 0 ? 'bg-rose-600 text-white hover:bg-rose-700 cursor-pointer' : 'bg-slate-200 text-slate-400 cursor-not-allowed'}`}
                >
                  <RotateCcw className="w-3.5 h-3.5" /> Undo Last Solve ({actionStack.length})
                </button>
              </div>
            </div>

            {/* Complaints Feed */}
            <div className="flex-1 p-6 max-w-5xl mx-auto w-full flex flex-col gap-4">
              {activeList
                .filter(c => selectedCategoryFilter === 'All' || c.category === selectedCategoryFilter)
                .filter(c => !searchId || c.id.toString().includes(searchId))
                .map(c => (
                  <div key={c.id} className="bg-white p-5 rounded-2xl border border-slate-200 shadow-sm flex flex-col md:flex-row gap-5 items-start md:items-center">
                    <img src={c.beforeImage} alt="Before" className="w-full md:w-40 h-28 object-cover rounded-xl border border-slate-200" />
                    
                    <div className="flex-1 flex flex-col">
                      <div className="flex items-center gap-3 mb-1.5">
                        <span className="text-xs font-bold text-slate-400">ID #{c.id}</span>
                        <span className={`text-xs font-bold px-2.5 py-0.5 rounded-md ${c.priorityLevel === 'CRITICAL' ? 'bg-rose-100 text-rose-700' : 'bg-amber-100 text-amber-700'}`}>
                          {c.priorityLevel} (Score {c.urgencyScore}/10)
                        </span>
                        <span className="text-xs font-semibold text-slate-800">{c.area} · {c.category}</span>
                      </div>
                      <p className="text-sm text-slate-700 mb-2 leading-relaxed">{c.description}</p>
                      <p className="text-xs text-slate-500 italic">AI Summary: {c.aiSummary}</p>
                    </div>

                    <button
                      onClick={() => setSolvingId(c.id)}
                      className="px-4 py-2.5 bg-emerald-600 hover:bg-emerald-700 text-white font-bold rounded-xl text-xs transition-colors shrink-0 cursor-pointer flex items-center gap-2"
                    >
                      <CheckCircle className="w-4 h-4" /> Mark as Solved
                    </button>
                  </div>
                ))}
            </div>
          </div>
        )}

        {/* VIEW 5: VERIFIED SOLVED GALLERY */}
        {activeTab === 'SOLVED' && (
          <div className="flex-1 p-6 max-w-6xl mx-auto w-full flex flex-col">
            <h2 className="text-2xl font-bold text-slate-900 mb-6">Verified Solved Complaints Gallery</h2>
            {solvedList.length === 0 ? (
              <div className="text-center py-16 text-slate-400">No solved complaints yet.</div>
            ) : (
              <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                {solvedList.map(c => (
                  <div key={c.id} className="bg-white p-6 rounded-2xl border border-slate-200 shadow-sm flex flex-col gap-4">
                    <div className="flex items-center justify-between">
                      <span className="text-sm font-bold text-slate-900">ID #{c.id} - {c.area}</span>
                      <span className="text-xs font-bold bg-emerald-100 text-emerald-800 px-2 py-0.5 rounded-md">VERIFIED RESOLVED</span>
                    </div>

                    <div className="grid grid-cols-2 gap-3">
                      <div className="flex flex-col gap-1">
                        <img src={c.beforeImage} alt="Before" className="w-full h-32 object-cover rounded-xl border border-slate-200" />
                        <span className="text-xs font-bold text-rose-600 text-center">BEFORE</span>
                      </div>
                      <div className="flex flex-col gap-1">
                        <img src={c.afterImage || c.beforeImage} alt="After" className="w-full h-32 object-cover rounded-xl border border-slate-200" />
                        <span className="text-xs font-bold text-emerald-600 text-center">AFTER</span>
                      </div>
                    </div>

                    <p className="text-xs text-slate-600"><strong>Resolved by:</strong> {c.solverName || 'Civic Volunteer Team'}</p>
                    <p className="text-xs text-slate-500 leading-relaxed"><strong>Issue:</strong> {c.description}</p>
                  </div>
                ))}
              </div>
            )}
          </div>
        )}
      </main>

      {/* Solve Modal Dialog */}
      {solvingId !== null && (
        <div className="fixed inset-0 bg-black/50 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-white p-6 rounded-2xl max-w-md w-full shadow-2xl flex flex-col gap-4">
            <h3 className="text-lg font-bold text-slate-900">Verify & Mark Complaint #{solvingId} as Solved</h3>
            <div>
              <label className="block text-xs font-bold text-slate-700 mb-1">Solver / Organization Name</label>
              <input
                type="text"
                value={solverNameInput}
                onChange={e => setSolverNameInput(e.target.value)}
                className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-emerald-500"
              />
            </div>
            <div className="flex justify-end gap-3 mt-4">
              <button
                onClick={() => setSolvingId(null)}
                className="px-4 py-2 border border-slate-300 text-slate-700 text-xs font-semibold rounded-lg hover:bg-slate-50 cursor-pointer"
              >
                Cancel
              </button>
              <button
                onClick={() => handleMarkSolved(solvingId)}
                className="px-4 py-2 bg-emerald-600 hover:bg-emerald-700 text-white text-xs font-bold rounded-lg shadow-sm cursor-pointer"
              >
                Confirm Resolution
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
