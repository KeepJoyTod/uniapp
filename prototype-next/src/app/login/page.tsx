"use client";

import { useRouter } from "next/navigation";
import { FormEvent, useState } from "react";
import { Camera } from "lucide-react";

export default function LoginPage() {
  const router = useRouter();
  const [phone, setPhone] = useState("17863026867");
  const [password, setPassword] = useState("");
  const [message, setMessage] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setMessage(null);
    setSubmitting(true);

    try {
      const response = await fetch("/api/auth/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ phone, password })
      });
      const body = (await response.json()) as { ok: boolean; message?: string };

      if (!body.ok) {
        setMessage(body.message ?? "登录失败");
        return;
      }

      const next = new URLSearchParams(window.location.search).get("next");
      router.replace(next ?? "/dashboard");
      router.refresh();
    } catch (error) {
      setMessage(error instanceof Error ? error.message : "登录失败");
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <main className="flex min-h-screen items-center justify-center bg-[#f5f7fb] px-4 py-10 text-slate-900">
      <section className="grid w-full max-w-5xl overflow-hidden rounded-[28px] border border-slate-200 bg-white shadow-xl lg:grid-cols-[1fr_420px]">
        <div className="bg-slate-950 px-8 py-10 text-white sm:px-12">
          <div className="flex items-center gap-3">
            <div className="flex h-11 w-11 items-center justify-center rounded-2xl bg-white text-slate-950">
              <Camera className="h-5 w-5" />
            </div>
            <div>
              <div className="text-lg font-semibold">一悦照相馆</div>
              <div className="text-sm text-slate-300">预约 / 门店 / 商品 / 订单</div>
            </div>
          </div>
          <div className="mt-16 max-w-md">
            <p className="text-sm text-slate-300">后台管理系统</p>
            <h1 className="mt-3 text-4xl font-semibold leading-tight">先把预约核心闭环跑起来</h1>
            <p className="mt-4 text-sm leading-6 text-slate-300">
              登录后进入看板，可以查看今日预约、门店、服务组、商品和订单；数据库未启动时会保留演示数据，方便先验 UI。
            </p>
          </div>
        </div>

        <form className="px-6 py-8 sm:px-8" onSubmit={handleSubmit}>
          <h2 className="text-2xl font-semibold">账号登录</h2>
          <p className="mt-2 text-sm text-slate-500">开发环境默认账号来自种子数据，可上线前替换。</p>

          <label className="mt-8 block text-sm font-medium text-slate-700">
            手机号
            <input
              className="mt-2 w-full rounded-xl border border-slate-200 px-3 py-2.5 outline-none transition focus:border-slate-500"
              value={phone}
              onChange={(event) => setPhone(event.target.value)}
              autoComplete="username"
            />
          </label>

          <label className="mt-4 block text-sm font-medium text-slate-700">
            密码
            <input
              className="mt-2 w-full rounded-xl border border-slate-200 px-3 py-2.5 outline-none transition focus:border-slate-500"
              value={password}
              onChange={(event) => setPassword(event.target.value)}
              type="password"
              autoComplete="current-password"
            />
          </label>

          <button
            className="mt-6 w-full rounded-xl bg-slate-950 px-4 py-2.5 text-sm font-medium text-white transition hover:bg-slate-800 disabled:cursor-not-allowed disabled:opacity-60"
            disabled={submitting}
          >
            {submitting ? "登录中" : "登录"}
          </button>

          {message ? <p className="mt-4 rounded-xl bg-red-50 px-4 py-3 text-sm text-red-700">{message}</p> : null}
        </form>
      </section>
    </main>
  );
}
