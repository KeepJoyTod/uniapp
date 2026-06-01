<template>
  <div class="p-2">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div v-show="showSearch" class="mb-[10px]">
        <el-card shadow="hover">
          <el-form ref="queryFormRef" :model="queryParams" :inline="true">
            <el-form-item label="关键字" prop="keyword">
              <el-input v-model="queryParams.keyword" placeholder="订单号/姓名/手机/外部单号" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="门店ID" prop="storeId">
              <el-input v-model="queryParams.storeId" placeholder="请输入门店ID" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="来源" prop="source">
              <el-select v-model="queryParams.source" placeholder="订单来源" clearable class="!w-[140px]">
                <el-option v-for="item in orderSourceOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
            <el-form-item label="方式" prop="bookingMethod">
              <el-select v-model="queryParams.bookingMethod" placeholder="预约方式" clearable class="!w-[140px]">
                <el-option v-for="item in bookingMethodOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
            <el-form-item label="状态" prop="status">
              <el-select v-model="queryParams.status" placeholder="订单状态" clearable class="!w-[140px]">
                <el-option v-for="item in orderStatusOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
            <el-form-item label="下单时间" class="!w-[330px]">
              <el-date-picker
                v-model="orderRange"
                value-format="YYYY-MM-DD HH:mm:ss"
                type="datetimerange"
                range-separator="-"
                start-placeholder="开始时间"
                end-placeholder="结束时间"
              />
            </el-form-item>
            <el-form-item label="到店时间" class="!w-[330px]">
              <el-date-picker
                v-model="arrivalRange"
                value-format="YYYY-MM-DD HH:mm:ss"
                type="datetimerange"
                range-separator="-"
                start-placeholder="开始时间"
                end-placeholder="结束时间"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
              <el-button icon="Refresh" @click="resetQuery">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </div>
    </transition>

    <el-card shadow="hover">
      <template #header>
        <el-row :gutter="10">
          <el-col :span="1.5">
            <el-button v-hasPermi="['yy:order:add']" type="primary" plain icon="Plus" @click="handleAdd">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button v-hasPermi="['yy:order:edit']" type="success" plain :disabled="single" icon="Edit" @click="handleUpdate()">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button v-hasPermi="['yy:order:remove']" type="danger" plain :disabled="multiple" icon="Delete" @click="handleDelete()">删除</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button v-hasPermi="['yy:order:export']" type="warning" plain icon="Download" @click="handleExport">导出</el-button>
          </el-col>
          <right-toolbar v-model:show-search="showSearch" @query-table="getList" />
        </el-row>
      </template>

      <el-table v-loading="loading" border stripe :data="orderList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="订单编号" prop="orderNo" min-width="150" fixed="left" show-overflow-tooltip />
        <el-table-column label="客户" min-width="150" show-overflow-tooltip>
          <template #default="scope">
            <div class="font-medium">{{ scope.row.customerName || '-' }}</div>
            <div class="text-xs text-gray-400">{{ scope.row.customerPhone || '-' }}</div>
          </template>
        </el-table-column>
        <el-table-column label="门店ID" prop="storeId" width="110" />
        <el-table-column label="来源" width="100">
          <template #default="scope">
            <el-tag :type="getOptionType(orderSourceOptions, scope.row.source)">{{ getOptionLabel(orderSourceOptions, scope.row.source) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="预约方式" width="110">
          <template #default="scope">
            <el-tag :type="getOptionType(bookingMethodOptions, scope.row.bookingMethod)" effect="plain">
              {{ getOptionLabel(bookingMethodOptions, scope.row.bookingMethod) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="下单时间" prop="orderTime" min-width="160" />
        <el-table-column label="到店时间" prop="arrivalTime" min-width="160" />
        <el-table-column label="状态" width="105" fixed="right">
          <template #default="scope">
            <el-tag :type="getOptionType(orderStatusOptions, scope.row.status)">
              {{ getOptionLabel(orderStatusOptions, scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="工位" prop="workstationNo" width="90" />
        <el-table-column label="外部订单号" prop="externalOrderId" min-width="150" show-overflow-tooltip />
        <el-table-column label="备注" prop="remark" min-width="160" show-overflow-tooltip />
        <el-table-column label="操作" width="210" fixed="right">
          <template #default="scope">
            <el-tooltip content="详情" placement="top">
              <el-button link type="primary" icon="View" @click="handleDetail(scope.row)" />
            </el-tooltip>
            <el-tooltip content="修改" placement="top">
              <el-button v-hasPermi="['yy:order:edit']" link type="primary" icon="Edit" @click="handleUpdate(scope.row)" />
            </el-tooltip>
            <el-dropdown trigger="click" @command="(status: string) => handleStatusCommand(scope.row, status)">
              <el-button v-hasPermi="['yy:order:edit']" link type="primary" icon="Switch" />
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item v-for="item in orderStatusOptions" :key="item.value" :command="item.value" :disabled="item.value === scope.row.status">
                    {{ item.label }}
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <el-tooltip content="删除" placement="top">
              <el-button v-hasPermi="['yy:order:remove']" link type="primary" icon="Delete" @click="handleDelete(scope.row)" />
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-if="total > 0" v-model:total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />
    </el-card>

    <el-dialog v-model="dialog.visible" :title="dialog.title" width="720px" append-to-body>
      <el-form ref="orderFormRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="订单编号" prop="orderNo">
              <el-input v-model="form.orderNo" placeholder="请输入订单编号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="门店ID" prop="storeId">
              <el-input v-model="form.storeId" placeholder="请输入门店ID" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="客户姓名" prop="customerName">
              <el-input v-model="form.customerName" placeholder="请输入客户姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="手机号" prop="customerPhone">
              <el-input v-model="form.customerPhone" placeholder="请输入客户手机号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="来源" prop="source">
              <el-select v-model="form.source" placeholder="请选择订单来源" class="w-full">
                <el-option v-for="item in orderSourceOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="预约方式" prop="bookingMethod">
              <el-select v-model="form.bookingMethod" placeholder="请选择预约方式" class="w-full">
                <el-option v-for="item in bookingMethodOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="下单时间" prop="orderTime">
              <el-date-picker v-model="form.orderTime" value-format="YYYY-MM-DD HH:mm:ss" type="datetime" placeholder="请选择下单时间" class="w-full" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="到店时间" prop="arrivalTime">
              <el-date-picker v-model="form.arrivalTime" value-format="YYYY-MM-DD HH:mm:ss" type="datetime" placeholder="请选择到店时间" class="w-full" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="订单状态" prop="status">
              <el-select v-model="form.status" placeholder="请选择订单状态" class="w-full">
                <el-option v-for="item in orderStatusOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="工位" prop="workstationNo">
              <el-input v-model="form.workstationNo" placeholder="例如：A01" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="外部单号" prop="externalOrderId">
              <el-input v-model="form.externalOrderId" placeholder="抖音/美团等外部订单号" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注" prop="remark">
              <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入备注、取消原因或服务说明" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>

    <el-drawer v-model="detailVisible" title="预约订单详情" size="520px" append-to-body>
      <el-descriptions v-if="detail" :column="1" border>
        <el-descriptions-item label="订单编号">{{ detail.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="客户">{{ detail.customerName }} / {{ detail.customerPhone }}</el-descriptions-item>
        <el-descriptions-item label="门店ID">{{ detail.storeId }}</el-descriptions-item>
        <el-descriptions-item label="来源">
          <el-tag :type="getOptionType(orderSourceOptions, detail.source)">{{ getOptionLabel(orderSourceOptions, detail.source) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="预约方式">{{ getOptionLabel(bookingMethodOptions, detail.bookingMethod) }}</el-descriptions-item>
        <el-descriptions-item label="下单时间">{{ detail.orderTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="到店时间">{{ detail.arrivalTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getOptionType(orderStatusOptions, detail.status)">{{ getOptionLabel(orderStatusOptions, detail.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="工位">{{ detail.workstationNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="外部订单号">{{ detail.externalOrderId || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注">{{ detail.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-drawer>
  </div>
</template>

<script setup name="YyOrder" lang="ts">
import { addYyOrder, delYyOrder, getYyOrder, listYyOrder, updateYyOrder } from '@/api/yy/order';
import type { YyOrderForm, YyOrderQuery, YyOrderVO } from '@/api/yy/order/types';
import {
  bookingMethodOptions,
  getOptionLabel,
  getOptionType,
  orderSourceOptions,
  orderStatusOptions
} from '@/views/yy/components/options';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const orderList = ref<YyOrderVO[]>([]);
const loading = ref(false);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const orderRange = ref<string[]>([]);
const arrivalRange = ref<string[]>([]);
const detailVisible = ref(false);
const detail = ref<YyOrderVO>();

const queryFormRef = ref<ElFormInstance>();
const orderFormRef = ref<ElFormInstance>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const initForm: YyOrderForm = {
  id: undefined,
  storeId: '',
  orderNo: '',
  customerName: '',
  customerPhone: '',
  source: 'LOCAL',
  bookingMethod: 'MANUAL',
  orderTime: '',
  arrivalTime: '',
  status: 'PENDING',
  workstationNo: '',
  externalOrderId: '',
  remark: ''
};

const data = reactive<PageData<YyOrderForm, YyOrderQuery>>({
  form: { ...initForm },
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    keyword: '',
    storeId: undefined,
    source: '',
    bookingMethod: '',
    status: ''
  },
  rules: {
    storeId: [{ required: true, message: '门店ID不能为空', trigger: 'blur' }],
    orderNo: [{ required: true, message: '订单编号不能为空', trigger: 'blur' }]
  }
});

const { form, queryParams, rules } = toRefs(data);

const buildQuery = () => {
  const query: YyOrderQuery = { ...queryParams.value };
  query.beginOrderTime = orderRange.value?.[0];
  query.endOrderTime = orderRange.value?.[1];
  query.beginArrivalTime = arrivalRange.value?.[0];
  query.endArrivalTime = arrivalRange.value?.[1];
  return query;
};

const getList = async () => {
  loading.value = true;
  try {
    const res = (await listYyOrder(buildQuery())) as any;
    orderList.value = res.rows ?? res.data ?? [];
    total.value = res.total ?? orderList.value.length;
  } finally {
    loading.value = false;
  }
};

const handleQuery = () => {
  queryParams.value.pageNum = 1;
  getList();
};

const resetQuery = () => {
  orderRange.value = [];
  arrivalRange.value = [];
  queryFormRef.value?.resetFields();
  handleQuery();
};

const handleSelectionChange = (selection: YyOrderVO[]) => {
  ids.value = selection.map((item) => item.id);
  single.value = selection.length !== 1;
  multiple.value = !selection.length;
};

const reset = () => {
  form.value = { ...initForm, orderNo: `YY${Date.now()}` };
  orderFormRef.value?.resetFields();
};

const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = '新增预约订单';
};

const handleUpdate = async (row?: YyOrderVO) => {
  reset();
  const id = row?.id || ids.value[0];
  const res = await getYyOrder(id);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = '修改预约订单';
};

const submitForm = () => {
  orderFormRef.value?.validate(async (valid: boolean) => {
    if (!valid) return;
    form.value.id ? await updateYyOrder(form.value) : await addYyOrder(form.value);
    proxy?.$modal.msgSuccess('保存成功');
    dialog.visible = false;
    getList();
  });
};

const cancel = () => {
  dialog.visible = false;
  reset();
};

const handleDelete = async (row?: YyOrderVO) => {
  const deleteIds = row?.id || ids.value;
  await proxy?.$modal.confirm(`是否确认删除预约订单 ${deleteIds}？`);
  await delYyOrder(deleteIds);
  proxy?.$modal.msgSuccess('删除成功');
  getList();
};

const handleExport = () => {
  proxy?.download('yy/order/export', buildQuery(), `yy_order_${new Date().getTime()}.xlsx`);
};

const handleDetail = async (row: YyOrderVO) => {
  const res = await getYyOrder(row.id);
  detail.value = res.data;
  detailVisible.value = true;
};

const handleStatusCommand = async (row: YyOrderVO, status: string) => {
  if (row.status === status) return;
  await proxy?.$modal.confirm(`确认将订单 ${row.orderNo} 状态改为“${getOptionLabel(orderStatusOptions, status)}”？`);
  await updateYyOrder({ ...row, status });
  proxy?.$modal.msgSuccess('状态已更新');
  getList();
};

onMounted(() => {
  getList();
});
</script>
