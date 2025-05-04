<script setup>


</script>

<template>
  <div style="width: 100vw;height: 100vh;overflow: hidden;display: flex">


    <div style="flex:1;">
      <el-image style="width: 100%;height: 100%;"
                src="src/assets/img/5.jpg"/>
    </div>


    <div class="welcome-title">
      <div style=" font-size: 60px;">欢迎使用篮球赛事智能化编排系统</div>

    </div>
    <div class="tech-style">
      <transition name="el-zoom-in-top">
        <router-view />
      </transition>



    </div>


    <div class="type-title">
      <div style=" font-size: 30px;margin: 20px"> &nbsp; &nbsp; &nbsp; &nbsp; &nbsp;·您的赛事编排专家，助力每一场热血对决！</div>
    </div>
    <div class="tech-style">
      <transition name="el-zoom-in-top">
        <router-view />
      </transition>



    </div>


  </div>

</template>

<style scoped>
.welcome-title{
  position: absolute ;
  top: 15px;
  width: auto !important;
  white-space: nowrap; /* 禁止换行 */
  left:50%;/*定位到水平居中线*/
  color: white;
  font-weight: bold;
  transform: translateX(-50%); /* 向左回退自身宽度50% */
  letter-spacing: 5px;  /* 字间距（按需调整数值）*/
  text-shadow: #ed7855 1px 1px 2px; /* 文本阴影：颜色、水平偏移、垂直偏移、模糊半径 */
  text-align: center;/*文字居中*/
}


.type-title {
  position: absolute ;
  top:13%;
  width: auto !important;
  white-space: nowrap; /* 禁止换行 */
  left:45%;/*定位到水平居中线*/
  color: white;
  font-weight: bold;
  transform: translateX(-50%); /* 向左回退自身宽度50% */
  letter-spacing: 5px;  /* 字间距（按需调整数值）*/
  text-shadow: #ed7855 1px 1px 2px; /* 文本阴影：颜色、水平偏移、垂直偏移、模糊半径 */
  text-align: center;/*文字居中*/
}

</style>