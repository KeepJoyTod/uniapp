const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const test = require('node:test');

const root = path.resolve(__dirname, '..');

function read(relativePath) {
  return fs.readFileSync(path.join(root, relativePath), 'utf8');
}

test('customer order response exposes backend after-sale rule decisions', () => {
  const controller = read('backend/src/main/java/com/amberstudio/order/CustomerOrderController.java');
  const policy = read('backend/src/main/java/com/amberstudio/order/CustomerOrderAfterSalePolicy.java');

  assert.match(policy, /MAX_RESCHEDULE_COUNT\s*=\s*1/);
  assert.match(policy, /RESCHEDULE_DEADLINE_HOURS\s*=\s*24/);
  assert.match(policy, /refundRatio\(Order order, LocalDateTime now\)/);
  assert.match(controller, /\.refundRule\(CustomerOrderAfterSalePolicy\.REFUND_RULE\)/);
  assert.match(controller, /\.rescheduleRule\(CustomerOrderAfterSalePolicy\.RESCHEDULE_RULE\)/);
  assert.match(controller, /\.canReschedule\(rescheduleDecision\.allowed\(\)\)/);
  assert.match(controller, /\.canCancel\(cancelDecision\.allowed\(\)\)/);
  assert.match(controller, /\.estimatedRefundAmount\(cancelDecision\.estimatedRefundAmount\(\)\)/);
});

test('customer cancel supports paid orders by creating refund requests and releasing schedule', () => {
  const controller = read('backend/src/main/java/com/amberstudio/order/CustomerOrderController.java');

  assert.doesNotMatch(controller, /!"PENDING_PAYMENT"\.equals\(order\.getOrderStatus\(\)\)[\s\S]{0,80}当前状态不可取消/);
  assert.match(controller, /evaluateCancel\(order,\s*LocalDateTime\.now\(\)\)/);
  assert.match(controller, /order\.setOrderStatus\(paidOrder \? "REFUNDING" : "CANCELLED"\)/);
  assert.match(controller, /refundService\.requestRefund\(/);
  assert.match(controller, /scheduleService\.updateStatus\(order\.getScheduleId\(\), "CANCELLED"\)/);
});

test('customer reschedule endpoint enforces ownership, deadline and count rules', () => {
  const service = read('backend/src/main/java/com/amberstudio/customer/RescheduleService.java');
  const controller = read('backend/src/main/java/com/amberstudio/customer/CustomerRescheduleController.java');

  assert.match(service, /evaluateReschedule\(order,\s*usedCount,\s*hasPending,\s*LocalDateTime\.now\(\)\)/);
  assert.match(service, /findByOrderIdOrderByCreatedAtDesc\(orderId\)/);
  assert.match(service, /order\.setOrderStatus\("PENDING_CONFIRM"\)/);
  assert.match(service, /public List<RescheduleRequest> history\(Long customerId, Long orderId\)/);
  assert.match(controller, /rescheduleService\.history\(customerId, id\)/);
});

test('mobile order center uses real after-sale APIs instead of placeholder toasts', () => {
  const page = read('src/pages/customer/orders/index.vue');
  const api = read('src/api/customer.ts');
  const types = read('src/types/clientPhoto.ts');

  assert.match(api, /export function rescheduleCustomerOrder/);
  assert.match(api, /\/orders\/\$\{encodeURIComponent\(orderId\)\}\/reschedule/);
  assert.match(types, /canReschedule\?: boolean/);
  assert.match(types, /estimatedRefundAmount\?: number/);
  assert.match(page, /rescheduleCustomerOrder\(order\.orderId/);
  assert.match(page, /cancelCustomerOrder\(order\.orderId,\s*afterSaleReason\.value\.trim\(\)/);
  assert.match(page, /预计退款/);
  assert.match(page, /剩余 \{\{ order\.rescheduleRemainingCount/);
  assert.doesNotMatch(page, /改期申请将在售后规则阶段开放/);
});
