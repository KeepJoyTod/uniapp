<template>
  <div class="p-2">
    <el-tabs v-model="activeTab" class="yy-photo-tabs">
      <el-tab-pane label="相册列表" name="album">
        <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
          <div v-show="showAlbumSearch" class="mb-[10px]">
            <el-card shadow="hover">
              <el-form ref="albumQueryFormRef" :model="albumQueryParams" :inline="true">
                <el-form-item label="门店ID" prop="storeId">
                  <el-input v-model="albumQueryParams.storeId" placeholder="请输入门店ID" clearable @keyup.enter="handleAlbumQuery" />
                </el-form-item>
                <el-form-item label="订单ID" prop="orderId">
                  <el-input v-model="albumQueryParams.orderId" placeholder="请输入订单ID" clearable @keyup.enter="handleAlbumQuery" />
                </el-form-item>
                <el-form-item label="相册名称" prop="albumName">
                  <el-input v-model="albumQueryParams.albumName" placeholder="请输入相册名称" clearable @keyup.enter="handleAlbumQuery" />
                </el-form-item>
                <el-form-item label="选片状态" prop="selectionStatus">
                  <el-select v-model="albumQueryParams.selectionStatus" placeholder="请选择状态" clearable class="!w-[140px]">
                    <el-option v-for="item in selectionStatusOptions" :key="item.value" :label="item.label" :value="item.value" />
                  </el-select>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" icon="Search" @click="handleAlbumQuery">搜索</el-button>
                  <el-button icon="Refresh" @click="resetAlbumQuery">重置</el-button>
                </el-form-item>
              </el-form>
            </el-card>
          </div>
        </transition>

        <el-card shadow="hover">
          <template #header>
            <el-row :gutter="10">
              <el-col :span="1.5">
                <el-button v-hasPermi="['yy:photoAlbum:add']" type="primary" plain icon="Plus" @click="handleAlbumAdd">新增相册</el-button>
              </el-col>
              <el-col :span="1.5">
                <el-button v-hasPermi="['yy:photoAlbum:edit']" type="success" plain :disabled="albumSingle" icon="Edit" @click="handleAlbumUpdate()">修改</el-button>
              </el-col>
              <el-col :span="1.5">
                <el-button v-hasPermi="['yy:photoAlbum:remove']" type="danger" plain :disabled="albumMultiple" icon="Delete" @click="handleAlbumDelete()">删除</el-button>
              </el-col>
              <el-col :span="1.5">
                <el-button v-hasPermi="['yy:photoAlbum:export']" type="warning" plain icon="Download" @click="handleAlbumExport">导出</el-button>
              </el-col>
              <right-toolbar v-model:show-search="showAlbumSearch" @query-table="getAlbumList" />
            </el-row>
          </template>

          <el-table v-loading="albumLoading" border stripe :data="albumList" @selection-change="handleAlbumSelectionChange">
            <el-table-column type="selection" width="55" align="center" />
            <el-table-column label="相册名称" prop="albumName" min-width="180" fixed="left" show-overflow-tooltip />
            <el-table-column label="门店ID" prop="storeId" width="100" />
            <el-table-column label="订单ID" prop="orderId" width="100" />
            <el-table-column label="选片状态" width="110">
              <template #default="scope">
                <el-tag :type="getOptionType(selectionStatusOptions, scope.row.selectionStatus)">
                  {{ getOptionLabel(selectionStatusOptions, scope.row.selectionStatus) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="公开令牌" prop="publicToken" min-width="160" show-overflow-tooltip />
            <el-table-column label="过期时间" prop="expireTime" min-width="160" />
            <el-table-column label="备注" prop="remark" min-width="160" show-overflow-tooltip />
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="scope">
                <el-tooltip content="修改" placement="top">
                  <el-button v-hasPermi="['yy:photoAlbum:edit']" link type="primary" icon="Edit" @click="handleAlbumUpdate(scope.row)" />
                </el-tooltip>
                <el-tooltip content="删除" placement="top">
                  <el-button v-hasPermi="['yy:photoAlbum:remove']" link type="primary" icon="Delete" @click="handleAlbumDelete(scope.row)" />
                </el-tooltip>
              </template>
            </el-table-column>
          </el-table>

          <pagination
            v-if="albumTotal > 0"
            v-model:total="albumTotal"
            v-model:page="albumQueryParams.pageNum"
            v-model:limit="albumQueryParams.pageSize"
            @pagination="getAlbumList"
          />
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="底片列表" name="asset">
        <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
          <div v-show="showAssetSearch" class="mb-[10px]">
            <el-card shadow="hover">
              <el-form ref="assetQueryFormRef" :model="assetQueryParams" :inline="true">
                <el-form-item label="门店ID" prop="storeId">
                  <el-input v-model="assetQueryParams.storeId" placeholder="请输入门店ID" clearable @keyup.enter="handleAssetQuery" />
                </el-form-item>
                <el-form-item label="相册ID" prop="albumId">
                  <el-input v-model="assetQueryParams.albumId" placeholder="请输入相册ID" clearable @keyup.enter="handleAssetQuery" />
                </el-form-item>
                <el-form-item label="文件名" prop="fileName">
                  <el-input v-model="assetQueryParams.fileName" placeholder="请输入文件名" clearable @keyup.enter="handleAssetQuery" />
                </el-form-item>
                <el-form-item label="是否已选" prop="isSelected">
                  <el-select v-model="assetQueryParams.isSelected" placeholder="请选择" clearable class="!w-[120px]">
                    <el-option v-for="item in yesNoOptions" :key="item.value" :label="item.label" :value="item.value" />
                  </el-select>
                </el-form-item>
                <el-form-item label="可见" prop="visible">
                  <el-select v-model="assetQueryParams.visible" placeholder="请选择" clearable class="!w-[120px]">
                    <el-option v-for="item in yesNoOptions" :key="item.value" :label="item.label" :value="item.value" />
                  </el-select>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" icon="Search" @click="handleAssetQuery">搜索</el-button>
                  <el-button icon="Refresh" @click="resetAssetQuery">重置</el-button>
                </el-form-item>
              </el-form>
            </el-card>
          </div>
        </transition>

        <el-card shadow="hover">
          <template #header>
            <el-row :gutter="10">
              <el-col :span="1.5">
                <el-button v-hasPermi="['yy:photoAsset:add']" type="primary" plain icon="Plus" @click="handleAssetAdd">新增底片</el-button>
              </el-col>
              <el-col :span="1.5">
                <el-button v-hasPermi="['yy:photoAsset:edit']" type="success" plain :disabled="assetSingle" icon="Edit" @click="handleAssetUpdate()">修改</el-button>
              </el-col>
              <el-col :span="1.5">
                <el-button v-hasPermi="['yy:photoAsset:remove']" type="danger" plain :disabled="assetMultiple" icon="Delete" @click="handleAssetDelete()">删除</el-button>
              </el-col>
              <el-col :span="1.5">
                <el-button v-hasPermi="['yy:photoAsset:export']" type="warning" plain icon="Download" @click="handleAssetExport">导出</el-button>
              </el-col>
              <right-toolbar v-model:show-search="showAssetSearch" @query-table="getAssetList" />
            </el-row>
          </template>

          <el-table v-loading="assetLoading" border stripe :data="assetList" @selection-change="handleAssetSelectionChange">
            <el-table-column type="selection" width="55" align="center" />
            <el-table-column label="缩略图" width="120">
              <template #default="scope">
                <el-image v-if="scope.row.fileUrl" :src="scope.row.fileUrl" fit="cover" :preview-src-list="[scope.row.fileUrl]" class="h-16 w-16 rounded" />
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column label="文件名" prop="fileName" min-width="180" fixed="left" show-overflow-tooltip />
            <el-table-column label="门店ID" prop="storeId" width="100" />
            <el-table-column label="相册ID" prop="albumId" width="100" />
            <el-table-column label="排序" prop="sort" width="80" />
            <el-table-column label="是否已选" width="100">
              <template #default="scope">
                <el-tag :type="getOptionType(yesNoOptions, scope.row.isSelected)">{{ getOptionLabel(yesNoOptions, scope.row.isSelected) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="可见" width="90">
              <template #default="scope">
                <el-tag :type="getOptionType(yesNoOptions, scope.row.visible)">{{ getOptionLabel(yesNoOptions, scope.row.visible) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="文件地址" prop="fileUrl" min-width="220" show-overflow-tooltip />
            <el-table-column label="备注" prop="remark" min-width="160" show-overflow-tooltip />
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="scope">
                <el-tooltip content="修改" placement="top">
                  <el-button v-hasPermi="['yy:photoAsset:edit']" link type="primary" icon="Edit" @click="handleAssetUpdate(scope.row)" />
                </el-tooltip>
                <el-tooltip content="删除" placement="top">
                  <el-button v-hasPermi="['yy:photoAsset:remove']" link type="primary" icon="Delete" @click="handleAssetDelete(scope.row)" />
                </el-tooltip>
              </template>
            </el-table-column>
          </el-table>

          <pagination
            v-if="assetTotal > 0"
            v-model:total="assetTotal"
            v-model:page="assetQueryParams.pageNum"
            v-model:limit="assetQueryParams.pageSize"
            @pagination="getAssetList"
          />
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="albumDialog.visible" :title="albumDialog.title" width="680px" append-to-body>
      <el-form ref="albumFormRef" :model="albumForm" :rules="albumRules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="门店ID" prop="storeId">
              <el-input v-model="albumForm.storeId" placeholder="请输入门店ID" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="订单ID" prop="orderId">
              <el-input v-model="albumForm.orderId" placeholder="请输入订单ID" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="相册名称" prop="albumName">
              <el-input v-model="albumForm.albumName" placeholder="请输入相册名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="选片状态" prop="selectionStatus">
              <el-select v-model="albumForm.selectionStatus" class="w-full">
                <el-option v-for="item in selectionStatusOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="公开令牌" prop="publicToken">
              <el-input v-model="albumForm.publicToken" placeholder="公开选片 token" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="过期时间" prop="expireTime">
              <el-date-picker v-model="albumForm.expireTime" value-format="YYYY-MM-DD HH:mm:ss" type="datetime" placeholder="请选择过期时间" class="w-full" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注" prop="remark">
              <el-input v-model="albumForm.remark" type="textarea" :rows="3" placeholder="请输入备注" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitAlbumForm">确 定</el-button>
          <el-button @click="albumDialog.visible = false">取 消</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="assetDialog.visible" :title="assetDialog.title" width="680px" append-to-body>
      <el-form ref="assetFormRef" :model="assetForm" :rules="assetRules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="门店ID" prop="storeId">
              <el-input v-model="assetForm.storeId" placeholder="请输入门店ID" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="相册ID" prop="albumId">
              <el-input v-model="assetForm.albumId" placeholder="请输入相册ID" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="文件名" prop="fileName">
              <el-input v-model="assetForm.fileName" placeholder="请输入文件名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="文件地址" prop="fileUrl">
              <el-input v-model="assetForm.fileUrl" placeholder="请输入文件地址" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="排序" prop="sort">
              <el-input-number v-model="assetForm.sort" :min="0" controls-position="right" class="w-full" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="是否已选" prop="isSelected">
              <el-radio-group v-model="assetForm.isSelected">
                <el-radio v-for="item in yesNoOptions" :key="item.value" :value="item.value">{{ item.label }}</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="可见" prop="visible">
              <el-radio-group v-model="assetForm.visible">
                <el-radio v-for="item in yesNoOptions" :key="item.value" :value="item.value">{{ item.label }}</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注" prop="remark">
              <el-input v-model="assetForm.remark" type="textarea" :rows="3" placeholder="请输入备注" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitAssetForm">确 定</el-button>
          <el-button @click="assetDialog.visible = false">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="YyPhoto" lang="ts">
import { addYyPhotoAlbum, delYyPhotoAlbum, getYyPhotoAlbum, listYyPhotoAlbum, updateYyPhotoAlbum } from '@/api/yy/photoAlbum';
import { addYyPhotoAsset, delYyPhotoAsset, getYyPhotoAsset, listYyPhotoAsset, updateYyPhotoAsset } from '@/api/yy/photoAsset';
import type { YyPhotoAlbumForm, YyPhotoAlbumQuery, YyPhotoAlbumVO } from '@/api/yy/photoAlbum/types';
import type { YyPhotoAssetForm, YyPhotoAssetQuery, YyPhotoAssetVO } from '@/api/yy/photoAsset/types';
import { getOptionLabel, getOptionType, selectionStatusOptions, yesNoOptions } from '@/views/yy/components/options';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const activeTab = ref('album');

const showAlbumSearch = ref(true);
const showAssetSearch = ref(true);
const albumList = ref<YyPhotoAlbumVO[]>([]);
const assetList = ref<YyPhotoAssetVO[]>([]);
const albumLoading = ref(false);
const assetLoading = ref(false);
const albumTotal = ref(0);
const assetTotal = ref(0);
const albumIds = ref<Array<string | number>>([]);
const assetIds = ref<Array<string | number>>([]);
const albumSingle = ref(true);
const albumMultiple = ref(true);
const assetSingle = ref(true);
const assetMultiple = ref(true);

const albumQueryFormRef = ref<ElFormInstance>();
const assetQueryFormRef = ref<ElFormInstance>();
const albumFormRef = ref<ElFormInstance>();
const assetFormRef = ref<ElFormInstance>();

const albumDialog = reactive<DialogOption>({ visible: false, title: '' });
const assetDialog = reactive<DialogOption>({ visible: false, title: '' });

const initAlbumForm: YyPhotoAlbumForm = {
  id: undefined,
  storeId: '',
  orderId: '',
  albumName: '',
  publicToken: '',
  selectionStatus: 'DRAFT',
  expireTime: '',
  remark: ''
};

const initAssetForm: YyPhotoAssetForm = {
  id: undefined,
  storeId: '',
  albumId: '',
  fileName: '',
  fileUrl: '',
  sort: 0,
  isSelected: '0',
  visible: '1',
  remark: ''
};

const albumData = reactive<PageData<YyPhotoAlbumForm, YyPhotoAlbumQuery>>({
  form: { ...initAlbumForm },
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    storeId: undefined,
    orderId: undefined,
    albumName: '',
    selectionStatus: ''
  },
  rules: {
    storeId: [{ required: true, message: '门店ID不能为空', trigger: 'blur' }],
    albumName: [{ required: true, message: '相册名称不能为空', trigger: 'blur' }]
  }
});

const assetData = reactive<PageData<YyPhotoAssetForm, YyPhotoAssetQuery>>({
  form: { ...initAssetForm },
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    storeId: undefined,
    albumId: undefined,
    fileName: '',
    isSelected: '',
    visible: ''
  },
  rules: {
    storeId: [{ required: true, message: '门店ID不能为空', trigger: 'blur' }],
    albumId: [{ required: true, message: '相册ID不能为空', trigger: 'blur' }],
    fileName: [{ required: true, message: '文件名不能为空', trigger: 'blur' }],
    fileUrl: [{ required: true, message: '文件地址不能为空', trigger: 'blur' }]
  }
});

const { form: albumForm, queryParams: albumQueryParams, rules: albumRules } = toRefs(albumData);
const { form: assetForm, queryParams: assetQueryParams, rules: assetRules } = toRefs(assetData);

const getAlbumList = async () => {
  albumLoading.value = true;
  try {
    const res = (await listYyPhotoAlbum(albumQueryParams.value)) as any;
    albumList.value = res.rows ?? res.data ?? [];
    albumTotal.value = res.total ?? albumList.value.length;
  } finally {
    albumLoading.value = false;
  }
};

const getAssetList = async () => {
  assetLoading.value = true;
  try {
    const res = (await listYyPhotoAsset(assetQueryParams.value)) as any;
    assetList.value = res.rows ?? res.data ?? [];
    assetTotal.value = res.total ?? assetList.value.length;
  } finally {
    assetLoading.value = false;
  }
};

const handleAlbumQuery = () => {
  albumQueryParams.value.pageNum = 1;
  getAlbumList();
};

const handleAssetQuery = () => {
  assetQueryParams.value.pageNum = 1;
  getAssetList();
};

const resetAlbumQuery = () => {
  albumQueryFormRef.value?.resetFields();
  handleAlbumQuery();
};

const resetAssetQuery = () => {
  assetQueryFormRef.value?.resetFields();
  handleAssetQuery();
};

const handleAlbumSelectionChange = (selection: YyPhotoAlbumVO[]) => {
  albumIds.value = selection.map((item) => item.id);
  albumSingle.value = selection.length !== 1;
  albumMultiple.value = !selection.length;
};

const handleAssetSelectionChange = (selection: YyPhotoAssetVO[]) => {
  assetIds.value = selection.map((item) => item.id);
  assetSingle.value = selection.length !== 1;
  assetMultiple.value = !selection.length;
};

const resetAlbum = () => {
  albumForm.value = { ...initAlbumForm };
  albumFormRef.value?.resetFields();
};

const resetAsset = () => {
  assetForm.value = { ...initAssetForm };
  assetFormRef.value?.resetFields();
};

const handleAlbumAdd = () => {
  resetAlbum();
  albumDialog.visible = true;
  albumDialog.title = '新增相册';
};

const handleAssetAdd = () => {
  resetAsset();
  assetDialog.visible = true;
  assetDialog.title = '新增底片';
};

const handleAlbumUpdate = async (row?: YyPhotoAlbumVO) => {
  resetAlbum();
  const id = row?.id || albumIds.value[0];
  const res = await getYyPhotoAlbum(id);
  Object.assign(albumForm.value, res.data);
  albumDialog.visible = true;
  albumDialog.title = '修改相册';
};

const handleAssetUpdate = async (row?: YyPhotoAssetVO) => {
  resetAsset();
  const id = row?.id || assetIds.value[0];
  const res = await getYyPhotoAsset(id);
  Object.assign(assetForm.value, res.data);
  assetDialog.visible = true;
  assetDialog.title = '修改底片';
};

const submitAlbumForm = () => {
  albumFormRef.value?.validate(async (valid: boolean) => {
    if (!valid) return;
    albumForm.value.id ? await updateYyPhotoAlbum(albumForm.value) : await addYyPhotoAlbum(albumForm.value);
    proxy?.$modal.msgSuccess('保存成功');
    albumDialog.visible = false;
    getAlbumList();
  });
};

const submitAssetForm = () => {
  assetFormRef.value?.validate(async (valid: boolean) => {
    if (!valid) return;
    assetForm.value.id ? await updateYyPhotoAsset(assetForm.value) : await addYyPhotoAsset(assetForm.value);
    proxy?.$modal.msgSuccess('保存成功');
    assetDialog.visible = false;
    getAssetList();
  });
};

const handleAlbumDelete = async (row?: YyPhotoAlbumVO) => {
  const deleteIds = row?.id || albumIds.value;
  await proxy?.$modal.confirm(`是否确认删除相册 ${deleteIds}？`);
  await delYyPhotoAlbum(deleteIds);
  proxy?.$modal.msgSuccess('删除成功');
  getAlbumList();
};

const handleAssetDelete = async (row?: YyPhotoAssetVO) => {
  const deleteIds = row?.id || assetIds.value;
  await proxy?.$modal.confirm(`是否确认删除底片 ${deleteIds}？`);
  await delYyPhotoAsset(deleteIds);
  proxy?.$modal.msgSuccess('删除成功');
  getAssetList();
};

const handleAlbumExport = () => {
  proxy?.download('yy/photoAlbum/export', albumQueryParams.value, `yy_photo_album_${new Date().getTime()}.xlsx`);
};

const handleAssetExport = () => {
  proxy?.download('yy/photoAsset/export', assetQueryParams.value, `yy_photo_asset_${new Date().getTime()}.xlsx`);
};

onMounted(() => {
  getAlbumList();
  getAssetList();
});
</script>
