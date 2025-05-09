<template>
<div style="height: 40px;background-color: rgba(246,235,239,0.82);
            border-bottom: 1px solid rgba(255,255,255,0.76);
            box-sizing: border-box;">
</div>

<!--菜单栏-->
<div  style="display:flex;">
    <div style="width: 150px;border-right: 1px solid #ddd;min-height: calc(100vh - 60px)">
      <el-menu style="border-right:0;background-color:rgb(138,174,211);width: 150px;height: 745px">
        <el-menu-item @click="goToPage('Picture')"  class="has-divider">系统首页</el-menu-item>
        <el-menu-item @click="goToPage('EventVenueManagement')" class="has-divider">赛事场地信息</el-menu-item>
        <el-menu-item @click="goToPage('EventAnnouncement')" class="has-divider">赛事公告</el-menu-item>
        <el-menu-item  class="has-divider">单人赛事</el-menu-item>
        <el-menu-item  class="has-divider">团体赛事</el-menu-item>
        <el-menu-item @click="goToPage('CompetitionScheduling')" class="has-divider">赛事编排</el-menu-item>

      </el-menu>

    </div>

  <div style="flex: 1;width: 0;background-color:rgb(235.9, 245.3, 255)">
            <router-view />

  </div>
</div>

  <template>
    <div class="admin-container">
      <!-- 原过渡包裹改为插槽 -->
      <router-view v-slot="{ Component }">
        <transition name="fade">
          <component :is="Component" />
        </transition>
      </router-view>
    </div>
  </template>





</template>

<script setup>


import router from "@/router/index.js";

const goToPage=(page)=>{
  router.push({name:page})
}


</script>
<style scoped>
.has-divider {
  position: relative;

}

.has-divider::after {
  content: "";
  position: absolute;
  left: 10px;
  right: 10px;
  bottom: 0;
  height: 1px;
  background-color: rgba(255, 255, 255, 0.78);

}
</style>