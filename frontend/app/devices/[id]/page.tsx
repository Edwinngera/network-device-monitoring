"use client";

import Link from "next/link";
import { FormEvent, useEffect, useState } from "react";
import ModalDialog from "@/components/ModalDialog";
import { DeviceDetail, DeviceStatus, DeviceType, getDevice, submitStatusReport, updateDevice } from "@/lib/api";

const deviceTypes: DeviceType[] = ["CPE", "ROUTER", "SWITCH", "ACCESS_POINT", "FIREWALL", "ONT"];

const statuses: DeviceStatus[] = ["ONLINE", "OFFLINE", "DEGRADED"];

export default function DeviceDetailsPage({ params }: { params: { id: string } }) {
  const [device, setDevice] = useState<DeviceDetail | null>(null);
  const [status, setStatus] = useState<DeviceStatus>("ONLINE");
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [statusDialogOpen, setStatusDialogOpen] = useState(false);
  const [editDialogOpen, setEditDialogOpen] = useState(false);
  const [editName, setEditName] = useState("");
  const [editType, setEditType] = useState<DeviceType>("ROUTER");
  const [editHost, setEditHost] = useState("");
  const [editLocation, setEditLocation] = useState("");

  async function load() {
    try {
      const data = await getDevice(params.id);
      setDevice(data);
      setError("");
    } catch (e) {
      setError(e instanceof Error ? e.message : "Failed to load device");
    }
  }

  useEffect(() => {
    void load();
  }, [params.id]);

  function openEdit() {
    if (!device) return;
    setEditName(device.deviceName);
    setEditType(device.deviceType);
    setEditHost(device.host);
    setEditLocation(device.location);
    setEditDialogOpen(true);
  }

  async function onEditSubmit(e: FormEvent) {
    e.preventDefault();
    try {
      await updateDevice(params.id, {
        deviceName: editName,
        deviceType: editType,
        host: editHost,
        location: editLocation
      });
      setEditDialogOpen(false);
      await load();
    } catch (e) {
      setError(e instanceof Error ? e.message : "Failed to update device");
    }
  }

  async function onSubmit(e: FormEvent) {
    e.preventDefault();
    await submitStatusReport(params.id, {
      status,
      message,
      timestamp: new Date().toISOString()
    });
    setMessage("");
    setStatusDialogOpen(false);
    await load();
  }

  if (error) {
    return (
      <main>
        <p className="notice">{error}</p>
        <Link href="/">Back</Link>
      </main>
    );
  }

  if (!device) {
    return <main>Loading...</main>;
  }

  return (
    <main>
      <p>
        <Link href="/">Back to devices</Link>
      </p>
      <h1>{device.deviceName}</h1>
      <p>
        {device.deviceType} at {device.location} ({device.host})
      </p>
      <p>
        Current: {device.currentStatus || "N/A"} | Last report:{" "}
        {device.lastReportAt ? new Date(device.lastReportAt).toLocaleString() : "N/A"} |{" "}
        <span className={`badge ${device.stale ? "bad" : "good"}`}>{device.stale ? "STALE" : "FRESH"}</span>
      </p>

      <section className="action-row" style={{ marginBottom: "1rem" }}>
        <button type="button" onClick={() => setStatusDialogOpen(true)}>Submit Status Report</button>
        <button type="button" className="btn-secondary" onClick={openEdit}>Edit Device</button>
      </section>

      <ModalDialog open={editDialogOpen} title="Edit Device" onClose={() => setEditDialogOpen(false)}>
        <form onSubmit={onEditSubmit}>
          <input value={editName} onChange={(e) => setEditName(e.target.value)} placeholder="Device name" required />
          <select value={editType} onChange={(e) => setEditType(e.target.value as DeviceType)}>
            {deviceTypes.map((dt) => (
              <option key={dt} value={dt}>{dt}</option>
            ))}
          </select>
          <input value={editHost} onChange={(e) => setEditHost(e.target.value)} placeholder="Hostname or IP" required />
          <input value={editLocation} onChange={(e) => setEditLocation(e.target.value)} placeholder="Location" required />
          <button type="submit">Save Changes</button>
        </form>
      </ModalDialog>

      <ModalDialog open={statusDialogOpen} title="Submit Status Report" onClose={() => setStatusDialogOpen(false)}>
        <form onSubmit={onSubmit}>
          <select value={status} onChange={(e) => setStatus(e.target.value as DeviceStatus)}>
            {statuses.map((s) => (
              <option key={s} value={s}>
                {s}
              </option>
            ))}
          </select>
          <textarea value={message} onChange={(e) => setMessage(e.target.value)} placeholder="Optional message" />
          <button type="submit">Submit</button>
        </form>
      </ModalDialog>

      <section className="panel">
        <h2>Recent Reports (max 20)</h2>
        <table className="table">
          <thead>
            <tr>
              <th>Timestamp</th>
              <th>Status</th>
              <th>Message</th>
            </tr>
          </thead>
          <tbody>
            {device.recentReports.map((r, index) => (
              <tr key={`${r.timestamp}-${index}`}>
                <td>{new Date(r.timestamp).toLocaleString()}</td>
                <td>{r.status}</td>
                <td>{r.message || "-"}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>
    </main>
  );
}
