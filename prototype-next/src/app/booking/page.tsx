"use client";

import { useEffect, useMemo, useState } from "react";
import { calculateSlotAvailability, filterBookingSlots, filterSlotsByDate, getFirstAvailableSlotIndex, reserveSlot } from "@/domain/booking";
import { SimpleTable } from "@/components/simple-table";
import { AppShell } from "@/components/app-shell";

type BookingOptions = {
  brand: { id: string; name: string };
  stores: Array<{ id: string; name: string }>;
  serviceGroups: Array<{ id: string; name: string; slotMinutes: number; capacityPerSlot: number }>;
  products: Array<{ id: string; serviceGroupId: string | null; name: string; priceCents: number; type: string }>;
  slots: Array<{ id: string; storeId: string; serviceGroupId: string; startsAt: string; endsAt: string; capacity: number; bookedCount: number }>;
};

const fallbackDate = "2026-06-01";
const fallbackStartAt = "2026-06-01T10:00:00";
const fallbackEndAt = "2026-06-01T10:30:00";

const fallbackBookingOptions: BookingOptions = {
  brand: { id: "seed-brand-id", name: "一悦照相馆" },
  stores: [{ id: "seed-store-id", name: "威海智慧谷店" }],
  serviceGroups: [{ id: "seed-service-group-id", name: "证件照预约", slotMinutes: 30, capacityPerSlot: 2 }],
  products: [{ id: "seed-product-id", serviceGroupId: "seed-service-group-id", name: "团购预约-定金20到店退", priceCents: 2000, type: "SERVICE" }],
  slots: [
    {
      id: "seed-slot-id",
      storeId: "seed-store-id",
      serviceGroupId: "seed-service-group-id",
      startsAt: fallbackStartAt,
      endsAt: fallbackEndAt,
      capacity: 2,
      bookedCount: 0
    }
  ]
};

export default function BookingPage() {
  const [storeId, setStoreId] = useState(fallbackBookingOptions.stores[0].id);
  const [serviceGroupId, setServiceGroupId] = useState(fallbackBookingOptions.serviceGroups[0].id);
  const [selectedDate, setSelectedDate] = useState(fallbackDate);
  const [slotIndex, setSlotIndex] = useState(0);
  const [productIndex, setProductIndex] = useState(0);
  const [customerName, setCustomerName] = useState("");
  const [customerPhone, setCustomerPhone] = useState("");
  const [result, setResult] = useState<{ ok: boolean; message: string; orderNo?: string } | null>(null);
  const [submitting, setSubmitting] = useState(false);
  const [options, setOptions] = useState<BookingOptions>(fallbackBookingOptions);

  useEffect(() => {
    let ignore = false;

    fetch("/api/booking-options")
      .then((response) => response.json())
      .then((body: { ok: boolean; options: BookingOptions | null }) => {
        if (!ignore && body.ok && body.options) {
          setOptions(body.options);
          setStoreId(body.options.stores[0]?.id ?? "");
          setServiceGroupId(body.options.serviceGroups[0]?.id ?? "");
          setSelectedDate(body.options.slots[0]?.startsAt.slice(0, 10) ?? new Date().toISOString().slice(0, 10));
        }
      })
      .catch(() => {
        // Keep the local fallback so the page remains usable before the database is started.
      });

    return () => {
      ignore = true;
    };
  }, []);

  const availableDates = useMemo(() => {
    return Array.from(new Set(options.slots.map((slot) => slot.startsAt.slice(0, 10))));
  }, [options.slots]);

  const filteredSlots = useMemo(() => {
    return filterSlotsByDate(filterBookingSlots(options.slots, storeId, serviceGroupId), selectedDate);
  }, [options.slots, selectedDate, serviceGroupId, storeId]);

  const filteredProducts = useMemo(() => {
    const matched = options.products.filter((product) => !serviceGroupId || !product.serviceGroupId || product.serviceGroupId === serviceGroupId);
    return matched.length ? matched : options.products;
  }, [options.products, serviceGroupId]);

  const visibleSlots = useMemo(() => filteredSlots, [filteredSlots]);
  const firstAvailableSlotIndex = getFirstAvailableSlotIndex(visibleSlots);
  const effectiveSlotIndex = visibleSlots[slotIndex] ? slotIndex : Math.max(firstAvailableSlotIndex, 0);

  const availability = useMemo(() => {
    const slot = visibleSlots[effectiveSlotIndex];
    if (!slot) {
      return { capacity: 0, used: 0, remaining: 0, isAvailable: false };
    }
    return calculateSlotAvailability({
      capacity: slot.capacity,
      bookedCount: slot.bookedCount,
      cancelledCount: 0
    });
  }, [effectiveSlotIndex, visibleSlots]);


  return (
    <AppShell title="客户预约" activePath="/booking">
      <div className="grid gap-6 xl:grid-cols-[1.2fr_1fr]">
        <section className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
          <h2 className="text-lg font-semibold">客户预约</h2>
          <p className="mt-1 text-sm text-slate-500">
            {options.brand.name} / {options.stores.find((store) => store.id === storeId)?.name ?? "默认门店"} / {options.serviceGroups.find((group) => group.id === serviceGroupId)?.name ?? "默认服务组"}
          </p>
          <div className="mt-4 grid gap-3 sm:grid-cols-2">
            <input
              className="rounded-xl border border-slate-200 px-3 py-2"
              placeholder="客户姓名"
              value={customerName}
              onChange={(event) => setCustomerName(event.target.value)}
            />
            <input
              className="rounded-xl border border-slate-200 px-3 py-2"
              placeholder="手机号"
              value={customerPhone}
              onChange={(event) => setCustomerPhone(event.target.value)}
            />
            <input
              className="rounded-xl border border-slate-200 px-3 py-2"
              type="date"
              min={availableDates[0]}
              value={selectedDate}
              onChange={(event) => {
                setSelectedDate(event.target.value);
                setSlotIndex(0);
              }}
            />
            <select
              className="rounded-xl border border-slate-200 px-3 py-2"
              value={storeId}
              onChange={(event) => {
                setStoreId(event.target.value);
                setSlotIndex(0);
              }}
            >
              {options.stores.map((store) => (
                <option key={store.id} value={store.id}>
                  {store.name}
                </option>
              ))}
            </select>
            <select
              className="rounded-xl border border-slate-200 px-3 py-2"
              value={serviceGroupId}
              onChange={(event) => {
                setServiceGroupId(event.target.value);
                setSlotIndex(0);
                setProductIndex(0);
              }}
            >
              {options.serviceGroups.map((group) => (
                <option key={group.id} value={group.id}>
                  {group.name}
                </option>
              ))}
            </select>
            <select className="rounded-xl border border-slate-200 px-3 py-2 sm:col-span-2" value={effectiveSlotIndex} onChange={(e) => setSlotIndex(Number(e.target.value))} disabled={!visibleSlots.length}>
              {visibleSlots.length ? (
                visibleSlots.map((slot, index) => {
                  const slotAvailability = calculateSlotAvailability({ capacity: slot.capacity, bookedCount: slot.bookedCount, cancelledCount: 0 });
                  return (
                    <option key={slot.id} value={index} disabled={!slotAvailability.isAvailable}>
                      {formatSlot(slot.startsAt)} / 可约 {slotAvailability.remaining}/{slot.capacity}
                    </option>
                  );
                })
              ) : (
                <option value={0}>当天暂无可预约时段</option>
              )}
            </select>
            <select className="rounded-xl border border-slate-200 px-3 py-2 sm:col-span-2" value={productIndex} onChange={(e) => setProductIndex(Number(e.target.value))}>
              {filteredProducts.map((product, index) => (
                <option key={product.id} value={index}>
                  {product.name} / ¥{product.priceCents / 100}
                </option>
              ))}
            </select>
          </div>
          <button
            className="mt-4 rounded-xl bg-slate-900 px-4 py-2 text-white transition hover:bg-slate-800"
            disabled={submitting || !availability.isAvailable}
            onClick={async () => {
              try {
                const liveSlot = visibleSlots[effectiveSlotIndex];
                if (!liveSlot) {
                  setResult({ ok: false, message: "当天暂无可预约时段" });
                  return;
                }
                const product = filteredProducts[productIndex] ?? fallbackBookingOptions.products[0];
                reserveSlot({ capacity: liveSlot.capacity, bookedCount: liveSlot.bookedCount, cancelledCount: 0 });
                if (!customerName || !customerPhone) {
                  setResult({ ok: false, message: "请填写客户姓名和手机号" });
                  return;
                }
                setSubmitting(true);
                const response = await fetch("/api/appointments", {
                  method: "POST",
                  headers: { "Content-Type": "application/json" },
                  body: JSON.stringify({
                    brandId: options.brand.id,
                    storeId: liveSlot.storeId,
                    serviceGroupId: liveSlot.serviceGroupId,
                    slotId: liveSlot.id,
                    productIds: [product.id],
                    source: product.type === "DOUYIN" ? "DOUYIN" : product.type === "MEITUAN" ? "MEITUAN" : "ONLINE",
                    bookingMethod: "ONLINE",
                    customerName,
                    customerPhone,
                    remark: "预约端提交"
                  })
                });
                const body = (await response.json()) as { ok: boolean; order?: { orderNo: string }; message?: string };
                setResult(body.ok && body.order ? { ok: true, message: "预约已提交", orderNo: body.order.orderNo } : { ok: false, message: body.message ?? "预约提交失败" });
              } catch (error) {
                setResult({ ok: false, message: error instanceof Error ? error.message : "预约失败" });
              } finally {
                setSubmitting(false);
              }
            }}
          >
            {submitting ? "提交中" : "提交预约"}
          </button>
          {result ? (
            <div className={result.ok ? "mt-3 rounded-xl bg-emerald-50 px-4 py-3 text-sm text-emerald-800" : "mt-3 rounded-xl bg-red-50 px-4 py-3 text-sm text-red-700"}>
              <p className="font-medium">{result.message}</p>
              {result.orderNo ? <p className="mt-1 text-lg font-semibold">{result.orderNo}</p> : null}
            </div>
          ) : null}
        </section>

        <section className="space-y-3">
          <h2 className="text-lg font-semibold">可预约时段</h2>
          <SimpleTable
            headers={["时间", "容量", "已用", "可用"]}
            rows={visibleSlots.map((slot) => {
              const a = calculateSlotAvailability({ capacity: slot.capacity, bookedCount: slot.bookedCount, cancelledCount: 0 });
              return [formatSlot(slot.startsAt), String(slot.capacity), String(slot.bookedCount), String(a.remaining)];
            })}
          />
          <p className="text-sm text-slate-500">
            当前选中时段可用：{availability.isAvailable ? "可预约" : "已满"}
          </p>
        </section>
      </div>
    </AppShell>
  );
}

function formatSlot(value: string) {
  return new Intl.DateTimeFormat("zh-CN", {
    month: "2-digit",
    day: "2-digit",
    hour: "2-digit",
    minute: "2-digit"
  }).format(new Date(value));
}
