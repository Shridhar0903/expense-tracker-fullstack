import { useState } from "react";
import UserConnect from "./components/UserConnect";

export default function App() {
  const [activeUser, setActiveUser] = useState(null);

  return (
    <div className="min-h-screen bg-slate-950 text-slate-100">
      <header className="border-b border-slate-800 bg-slate-900/60">
        <div className="mx-auto flex max-w-4xl items-center justify-between px-4 py-4">
          <div>
            <h1 className="text-xl font-bold text-white">Expense Tracker</h1>
            <p className="text-xs text-slate-400">
              React + Vite + Tailwind v4 starter
            </p>
          </div>
          <span className="text-xs text-slate-400">
            {activeUser ? activeUser.email : "Not connected"}
          </span>
        </div>
      </header>

      <main className="mx-auto max-w-4xl space-y-6 px-4 py-8">
        <UserConnect activeUser={activeUser} onConnect={setActiveUser} />

        <div className="rounded-xl border border-dashed border-slate-800 p-6 text-sm text-slate-400">
          Next: Wallets &amp; Expenses sections (after backend API wiring).
        </div>
      </main>
    </div>
  );
}