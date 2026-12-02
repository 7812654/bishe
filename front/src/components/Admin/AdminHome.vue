<template>
  <div class="header">

    <span class="system-name">
      <img src="@/assets/img/欢迎.png" alt="" style="width: 30px; height: 30px; margin-right: 5px;">欢迎使用篮球赛事智能化编排系统</span>

  </div>

<!--菜单栏-->
<div  style="display:flex;">
    <div style="width: 150px;border-right: 1px solid #ddd;min-height: calc(100vh - 60px)">
      <el-menu style="border-right:0;background-color:rgb(138,174,211);width: 150px;height: 655px">
        <el-menu-item @click="goToPage('Picture')"  class="has-divider"
                      style="height:90px;font-weight: bold; color: #000;font-size: 18px">
          <img src="@/assets/img/首页.png" alt="" style="width: 30px; height: 30px; margin-right: 5px;">
          系统首页</el-menu-item>
        <el-menu-item @click="goToPage('EventVenueManagement')" class="has-divider"
                      style="height:90px;font-weight: bold; color: #000;font-size: 18px">
          <img src="@/assets/img/赛事场地.png" alt="" style="width: 30px; height: 30px; margin-right: 5px;">
          场地信息</el-menu-item>
        <el-menu-item @click="goToPage('EventAnnouncement')" class="has-divider"
                      style="height:90px;font-weight: bold; color: #000;font-size: 18px">
          <img src="@/assets/img/赛事公告.png" alt="" style="width: 30px; height: 30px; margin-right: 5px;">
          赛事公告</el-menu-item>
        <el-menu-item  @click="goToPage('solo')" class="has-divider"
                       style="height:90px;font-weight: bold; color: #000;font-size: 18px">
          <img src="@/assets/img/单人赛事.png" alt="" style="width: 30px; height: 30px; margin-right: 5px;">
          单人赛事</el-menu-item>
        <el-menu-item  @click="goToPage('team')" class="has-divider"
                       style="height:90px;font-weight: bold; color: #000;font-size: 18px">
          <img src="@/assets/img/团体赛事.png" alt="" style="width: 30px; height: 30px; margin-right: 5px;">
          团体赛事</el-menu-item>
        <el-menu-item @click="goToPage('CompetitionScheduling')" class="has-divider"
                      style="height:90px;font-weight: bold; color: #000;font-size: 18px">
          <img src="@/assets/img/赛程.png" alt="" style="width: 30px; height: 30px; margin-right: 5px;">
          赛事编排</el-menu-item>

      </el-menu>

    </div>

  <div style="flex: 1;width: 0;height:655px;background-color:rgb(235.9, 245.3, 255)">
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

.system-name {
  padding: 3px 6px;
  font-size: 30px;
  font-weight: bolder;
}

.header {
  height: 60px;
  background: linear-gradient(to right, rgba(246, 229, 233, 0.99), #e9f4ff);
  border-bottom: 1px solid rgba(255, 255, 255, 0.76);
  box-sizing: border-box;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}
</style>