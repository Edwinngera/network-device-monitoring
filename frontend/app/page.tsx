"use client";

import Link from "next/link";
import { FormEvent, useEffect, useState } from "react";
import ModalDialog from "@/components/ModalDialog";
import {
  DeviceStatus,
  DeviceSummary,
  DeviceType,
  listDevices,
  registerDevice,
  submitStatusReport,
  updateDevice
} from "@/lib/api";

const deviceTypes: DeviceType[] = ["CPE", "ROUTER", "SWITCH", "ACCESS_POINT", "FIREWALL", "ONT"];
const statuses: DeviceStatus[] = ["ONLINE", "OFFLINE", "DEGRADED"];

export default function HomePage() {
  const [devices, setDevices] = useState<DeviceSummary[]>([]);
  const [error, setError] = useState("");

  const [deviceName, setDeviceName] = useState("");
  const [deviceType, setDeviceType] = useState<DeviceType>("ROUTER");
  const [host, setHost] = useState("");
  const [location, setLocation] = useState("");

  const [reportDeviceId, setReportDeviceId] = useState("");
  const [status, setStatus] = useState<DeviceStatus>("ONLINE");
  const [message, setMessage] = useState("");

  const [registerDialogOpen, setRegisterDialogOpen] = useState(false);
  const [statusDialogOpen, setStatusDialogOpen] = useState(false);
  const [editTarget, setEditTarget] = useState<DeviceSummary | null>(null);
  const [editName, setEditName] = useState("");
  const [editType, setEditType] = useState<DeviceType>("ROUTER");
  const [editHost, setEditHost] = useState("");
  const [editLocation, setEditLocation] = useState("");

  async function loadDevices() {
    try {
      const data = await listDevices();
      setDevices(data);
      if (!reportDeviceId && data.length > 0) {
        setReportDeviceId(data[0].id);
      }
      setError("");
    } catch (e) {
      setError(e instanceof Error ? e.message : "Unable to load devices");
    }
  }

  useEffect(() => {
    void loadDevices();
  }, []);

  function openEdit(d: DeviceSummary) {
    setEditTarget(d);
    setEditName(d.deviceName);
    setEditType(d.deviceType);
    setEditHost(d.host);
    setEditLocation(d.location);
  }

  async function handleEdit(e: FormEvent) {
    e.preventDefault();
    if (!editTarget) return;
    try {
      await updateDevice(editTarget.id, {
        deviceName: editName,
        deviceType: editType,
        host: editHost,
        location: editLocation
      });
      setEditTarget(null);
      await loadDevices();
    } catch (e) {
      setError(e instanceof Error ? e.message : "Unable to update device");
    }
  }

  async function handleRegister(e: FormEvent) {
    e.preventDefault();
    try {
      await registerDevice({ deviceName, deviceType, host, location });
      setDeviceName("");
      setHost("");
      setLocation("");
      setRegisterDialogOpen(false);
      await loadDevices();
    } catch (e) {
      setError(e instanceof Error ? e.message : "Unable to register device");
    }
  }

  async function handleStatusSubmit(e: FormEvent) {
    e.preventDefault();
    if (!reportDeviceId) {
      return;
    }

    try {
      await submitStatusReport(reportDeviceId, {
        status,
        message,
        timestamp: new Date().toISOString()
      });
      setMessage("");
      setStatusDialogOpen(false);
      await loadDevices();
    } catch (e) {
      setError(e instanceof Error ? e.message : "Unable to submit status report");
    }
  }

  return (
    <main>
      <h1>Network Device Monitoring Service</h1>
      <p>Register infrastructure assets, submit health reports, and identify stale devices instantly.</p>

      {error ? <p className="notice">{error}</p> : null}

      <section className="panel action-row">
        <button type="button" onClick={() => setRegisterDialogOpen(true)}>
          Register Device
        </button>
        <button type="button" onClick={() => setStatusDialogOpen(true)}>
          Submit Status Report
        </button>
      </section>

      <ModalDialog open={registerDialogOpen} title="Register Device" onClose={() => setRegisterDialogOpen(false)}>
        <form onSubmit={handleRegister}>
          <input value={deviceName} onChange={(e) => setDeviceName(e.target.value)} placeholder="Device name" required />
          <select value={deviceType} onChange={(e) => setDeviceType(e.target.value as DeviceType)}>
            {deviceTypes.map((dt) => (
              <option key={dt} value={dt}>
                {dt}
              </option>
            ))}
          </select>
          <input value={host} onChange={(e) => setHost(e.target.value)} placeholder="Hostname or IP" required />
          <input value={location} onChange={(e) => setLocation(e.target.value)} placeholder="Location" required />
          <button type="submit">Save Device</button>
        </form>
      </ModalDialog>

      <ModalDialog open={statusDialogOpen} title="Submit Status Report" onClose={() => setStatusDialogOpen(false)}>
        <form onSubmit={handleStatusSubmit}>
          <select value={reportDeviceId} onChange={(e) => setReportDeviceId(e.target.value)} required>
            <option value="">Select device</option>
            {devices.map((d) => (
              <option key={d.id} value={d.id}>
                {d.deviceName} ({d.id.slice(0, 8)})
              </option>
            ))}
          </select>
          <select value={status} onChange={(e) => setStatus(e.target.value as DeviceStatus)}>
            {statuses.map((s) => (
              <option key={s} value={s}>
                {s}
              </option>
            ))}
          </select>
          <textarea value={message} onChange={(e) => setMessage(e.target.value)} placeholder="Optional diagnostic message" />
          <button type="submit">Send Report</button>
        </form>
      </ModalDialog>

      <ModalDialog open={editTarget !== null} title="Edit Device" onClose={() => setEditTarget(null)}>
        <form onSubmit={handleEdit}>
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

      <section className="panel" style={{ marginTop: "1rem" }}>
        <h2>Registered Devices</h2>
        <table className="table">
          <thead>
            <tr>
              <th>Name</th>
              <th>Type</th>
              <th>Host</th>
              <th>Current Status</th>
              <th>Last Report</th>
              <th>Stale</th>
              <th>Details</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {devices.map((d) => (
              <tr key={d.id}>
                <td>{d.deviceName}</td>
                <td>{d.deviceType}</td>
                <td>{d.host}</td>
                <td>{d.currentStatus || "N/A"}</td>
                <td>{d.lastReportAt ? new Date(d.lastReportAt).toLocaleString() : "N/A"}</td>
                <td>
                  <span className={`badge ${d.stale ? "bad" : "good"}`}>{d.stale ? "STALE" : "FRESH"}</span>
                </td>
                <td>
                  <Link href={`/devices/${d.id}`}>View</Link>
                </td>
                <td>
                  <button type="button" className="btn-secondary" onClick={() => openEdit(d)}>Edit</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>
    </main>
  );
}
