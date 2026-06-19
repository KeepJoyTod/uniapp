<template>
  <view class="page-shell">
    <web-view :src="webUrl" />
  </view>
</template>

<script setup lang="ts">
import { ref, onLoad } from '@dcloudio/uni-app';

const webUrl = ref('');

onLoad((query) => {
  webUrl.value = String(query?.url || '').trim();
  if (query?.title) {
    uni.setNavigationBarTitle({ title: String(query.title) });
  }
});
</script>

<style lang="scss" scoped>
.page-shell {
  width: 100%;
  height: 100vh;
}
</style>
