import { useState } from "react";
import {connectUserApi} from "../services/app";

export default function UserConnect({ activeUser, onConnect }) {
  const [name, setName] = useState("");
  const [email, setEmail] = useState("");

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");


  async function handleSubmit(e) {
    e.preventDefault();
    console.log("submit fired",{ name, email });
    const trimmedName = name.trim();
    const trimmedEmail = email.trim();
    if (!trimmedName || !trimmedEmail) return;

    setLoading(true);
    setError("");

    try {
      const userData = await connectUserApi({ name: trimmedName, email: trimmedEmail });
      onConnect(userData);
    } catch (err) {
      setError("Failed to connect user.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <section className="rounded-xl border border-slate-800 bg-slate-900 p-5">
      <div className="mb-4 flex items-center justify-between gap-2">
        <h2 className="text-lg font-semibold text-white">User Connect</h2>
        {activeUser && (
          <span className="rounded-full bg-emerald-500/15 px-3 py-1 text-xs font-medium text-emerald-300">
            Connected: {activeUser.name}
          </span>
        )}
      </div>

      <form onSubmit={handleSubmit} className="grid gap-3 sm:grid-cols-3">
        <input
          type="text"
          placeholder="Name (e.g. Rohan)"
          value={name}
          onChange={(e) => setName(e.target.value)}
          className="rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-white placeholder-slate-500 focus:border-emerald-400 focus:outline-none"
        />
        <input
          type="email"
          placeholder="Email (e.g. rohan@mail.com)"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          className="rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-white placeholder-slate-500 focus:border-emerald-400 focus:outline-none"
        />
        <button
          type="submit"
          className="rounded-lg bg-emerald-500 px-4 py-2 text-sm font-semibold text-slate-950 hover:bg-emerald-400"
        >
          Connect User
        </button>
      </form>
    </section>
  );
}