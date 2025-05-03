<template>
  <div class="card" style="padding: 10px">
    <el-input style="width: 200px;margin-right: 5px" placeholder="请输入名称查询" >
      <template #prefix>
        <el-icon><Search/></el-icon>
      </template>
    </el-input>
    <el-button type="primary">查 询</el-button>
  </div>
  <!--添加民宿-->
  <div class="card" style="padding: 3px">
    <el-button @click="dialogFormVisible = true" type="primary"><el-icon><Edit /></el-icon>添加民宿</el-button>
    <el-dialog v-model="dialogFormVisible" title="添加民宿信息" width="650" >
      <el-form :model="form" :rules="rules" ref="refForm" >
        <!--1-->
        <el-form-item label="房间名称：" :label-width="formLabelWidth" style="font-weight: bold;" >
          <el-input v-model="form.name" autocomplete="off" />
        </el-form-item>
        <!--2-->
        <el-form-item label="房间类型：" :label-width="formLabelWidth" style="font-weight: bold;">
          <el-select v-model="form.type" placeholder="请选择房间类型">
            <el-option label="大床房" value="大床房"/>
            <el-option label="双床房" value="双床房" />
            <el-option label="高级大床房" value="高级大床房" />
            <el-option label="景观房"  value="景观房"/>
            <el-option label="豪华家庭房" value="豪华家庭房"/>
          </el-select>
        </el-form-item>
        <!--3 -->
        <el-form-item label="地理位置：" :label-width="formLabelWidth" style="font-weight: bold;">
          <!-- 新增省级选择框 -->
          <el-select
              v-model="form.province"
              placeholder="请选择省份"
              style="width: 240px; margin-right: 10px;"
              @change="loadCitiesByProvince"
          >
            <el-option value="" label="请选择省份" />
            <el-option v-for="province in provinces" :key="province.code" :label="province.name" :value="province.code" />
          </el-select>

          <!-- 原有城市选择框（改为动态加载） -->
          <el-select
              v-model="form.city"
              placeholder="请选择城市"
              style="width: 240px; margin-right: 10px;"
              @change="loadDistrictsByCity"
          >
            <el-option value="" label="请选择城市" />
            <el-option v-for="city in cities" :key="city.code" :label="city.name" :value="city.code" />
          </el-select>

          <!-- 原有区县选择框（改为动态加载） -->
          <el-select
              v-model="form.district"
              placeholder="请选择区"
              style="width: 240px"
          >
            <el-option value="" label="请选择区" />
            <el-option v-for="district in districts" :key="district.code" :label="district.name" :value="district.code" />
          </el-select>
        </el-form-item>
        <!--4-->
        <el-form-item label="详细地址：" :label-width="formLabelWidth" style="font-weight: bold;" >
          <el-input v-model="form.address" autocomplete="off" />
        </el-form-item>
        <!--5-->
        <el-form-item label="房间价格：" :label-width="formLabelWidth" style="font-weight: bold;" prop="price" >
          <el-input v-model="form.price" autocomplete="off" placeholder="单位：元（只需填数字即可）"/>
        </el-form-item>
        <!--6-->
        <el-form-item label="可住人数：" :label-width="formLabelWidth" style="font-weight: bold;" prop="peopleNum">
          <el-input v-model="form.peopleNum" autocomplete="off" placeholder="（只需填数字即可）"/>
        </el-form-item>
        <!--7-->
        <el-form-item label="房间介绍：" :label-width="formLabelWidth" style="font-weight: bold;"  >
          <el-input v-model="form.commend" autocomplete="off" />
        </el-form-item>

        <!--8多选框 -->
        <div class="divStyle" style="width: 550px;margin-left: 35px;height: 350px;">
          <div style="font-weight: bold;margin-bottom: 5px">请选择要添加的标签:</div>
          <br>&nbsp;&nbsp;客房设施
          <div style="margin: 5px; display: flex; flex-wrap: wrap; gap: 10px;">
            <el-checkbox-group v-model="form.facilities" >
              <el-checkbox label="空调" border size="small" />
              <el-checkbox label="WiFi" border size="small" />
              <el-checkbox label="遮光窗帘" border size="small" />
              <el-checkbox label="电动窗帘" border size="small" />
              <el-checkbox label="液晶电视" border size="small" />
              <el-checkbox label="智能门锁" border size="small" />
              <el-checkbox label="投影仪" border size="small" />
              <el-checkbox label="24小时热水" border size="small" />
              <el-checkbox label="智能插座" border size="small" />
            </el-checkbox-group>
          </div>

          &nbsp;&nbsp;洗浴用品
          <div style="margin: 5px; display: flex; flex-wrap: wrap; gap: 10px;">
            <el-checkbox-group v-model="form.toiletries">
              <el-checkbox label="牙具" border size="small" />
              <el-checkbox label="沐浴露" border size="small" />
              <el-checkbox label="洗发水" border size="small" />
              <el-checkbox label="香皂" border size="small" />
              <el-checkbox label="梳子" border size="small" />
              <el-checkbox label="剃须刀" border size="small" />
              <el-checkbox label="浴巾" border size="small" />
              <el-checkbox label="拖鞋" border size="small" />
              <el-checkbox label="毛巾" border size="small" />
            </el-checkbox-group>
          </div>
          &nbsp;&nbsp;食品饮品
          <div style="margin: 5px; display: flex; flex-wrap: wrap; gap: 10px;">
            <el-checkbox-group v-model="form.foods">
              <el-checkbox label="瓶装水" border size="small" />
              <el-checkbox label="热水壶" border size="small" />
              <el-checkbox label="速食" border size="small" />

            </el-checkbox-group>
          </div>

        </div>
        <!--9添加图片 -->
        <div class="divStyle" style="width: 550px;margin-left: 35px;height: 430px;">
          <div style="display: flex; align-items: center;">
            <el-button @click="openFileInput"  >添加民宿照片</el-button>
            <div style="color: #8d8d8d; font-size: small; margin-left: 10px;">
              最多能添加 {{ maxNum }} 张图片，点击图片可以删除。
            </div>
          </div>
          <input
              ref="fileInputRef"
              type="file"
              accept="image/*"
              multiple
              @change="handleFileChange"
              style="display: none"
          />
          <div class="image-preview" v-if="imageUrls.length > 0">
            <img
                v-for="(url, index) in imageUrls"
                :key="index"
                :src="url"
                alt="预览图片"
                style="max-width: 260px; max-height: 200px; margin: 5px"
                @click="removeImage(index)"
            />
          </div>
        </div>

      </el-form>
      <!--底部 -->
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="save">保存</el-button>
          <el-button @click="cancel">取消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
  <!--民宿信息展示-->
  <div class="card" style="min-height: calc(100vh - 80px)">
    <el-table stripe>
      <el-table-column label="序号"></el-table-column>
      <el-table-column label="ID"></el-table-column>
      <el-table-column label="名称"></el-table-column>
      <el-table-column label="图片"></el-table-column>
      <el-table-column label="房间类型"></el-table-column>
      <el-table-column label="状态"></el-table-column>
      <el-table-column label="操作"></el-table-column>
    </el-table>
  </div>
</template>

<script lang="ts" setup>
import {Edit, Search} from "@element-plus/icons-vue";
import { reactive, ref, onMounted } from 'vue'
import { ElForm, ElMessage } from 'element-plus';
import axios, {post} from 'axios';

const dialogFormVisible = ref(false)
const formLabelWidth = ref('120px');


const form = reactive({
  name: '',
  province: '', // 省级编码
  city: '',     // 市级编码
  district: '',  // 区级编码
  address: '',
  type: '',
  price: '',
  peopleNum: '',
  commend: '',
  facilities:[],
  toiletries:[],
  foods:[],
  imageUrls: [],
})

const provinces = ref([]);
const cities = ref([]);
const districts = ref([]);
const refForm = ref();
const validatePeopleNumber = (rule, value, callback) => {
  if (/^\d+$/.test(value)) {
    callback();
  } else {
    callback(new Error('只能输入数字'));
  }
};
const validatePrice = (rule, value, callback) => {
  // 正则表达式，匹配整数或者最多两位小数的数字
  if (/^\d+(\.\d{1,2})?$/.test(value)) {
    callback();
  } else {
    callback(new Error('只能输入精度为 2 的数字'));
  }
};
const rules = {
  peopleNum: [
    { validator: validatePeopleNumber, trigger: ['blur', 'change'] }
  ],
  price: [
    { validator: validatePrice, trigger: ['blur', 'change'] }
  ],
};
const fileInputRef = ref<HTMLInputElement | null>(null);
const imageUrls = ref<string[]>([]);
const maxNum = 4;
const save = () => {

  dialogFormVisible.value = false;
  form.imageUrls = imageUrls.value;
  refForm.value.validate((valid) => {
    if (valid) {

      const formData = {
        name: form.name,
        province: form.province,
        city: form.city,
        district: form.district,
        address: form.address,
        type: form.type,
        price: parseFloat(form.price), // 转换为数字
        peopleNum: parseInt(form.peopleNum), // 转换为数字
        commend: form.commend,
        facilities: form.facilities.join(','), // 转换为字符串
        toiletries: form.toiletries.join(','), // 转换为字符串
        foods: form.foods.join(','), // 转换为字符串
        imageUrls: form.imageUrls.join(',')//加上join，太长了，不加join是数组，不让传给后端
      };
      console.log(formData.imageUrls)

      axios.post("/api/merchant/AddRoom", formData,{
        headers: {
          'Content-Type': 'application/json'
        }
      })
          .then((response) => {
            // 处理成功响应

            ElMessage.success(response.data.message || "保存成功！");
          })
          .catch((error) => {

            // 处理错误响应
            console.error("保存失败:", error);
            ElMessage.error("保存失败，请检查网络或输入内容！");
          });
    }
  });
  //
  // window.location.reload();
};






const cancel = () => {
  dialogFormVisible.value = false;
  window.location.reload();
};
const openFileInput = () => {
  if (fileInputRef.value) {
    fileInputRef.value.click();
  }
};
const handleFileChange = (event: Event) => {
  const input = event.target as HTMLInputElement;
  const files = input.files;
  if (files) {
    const remainsNum = maxNum - imageUrls.value.length;
    if (remainsNum <= 0) {
      ElMessage.warning('最多只能添加4张图片。');
      return;
    }
    const validFiles = Array.from(files).slice(0, remainsNum);
    for (let i = 0; i < validFiles.length; i++) {
      const file = validFiles[i];
      const reader = new FileReader();
      reader.onload = (e) => {
        if (e.target) {
          imageUrls.value.push(e.target.result as string);
        }
      };
      reader.readAsDataURL(file);
    }
    if (files.length > remainsNum) {
      ElMessage.warning('由于最多只能添加4张图片，部分图片未被添加。');
    }
  }
};

const removeImage = (index: number) => {
  imageUrls.value.splice(index, 1);
};

// 获取所有省份
const getProvinces = async () => {
  try {
    const response = await axios.get('/api/areas/provinces');
    provinces.value = response.data;

  } catch (error) {
    console.error('获取省份数据失败:', error);
    ElMessage.error('获取省份数据失败，请稍后重试');
  }
};

// 根据省份编码加载城市
const loadCitiesByProvince = async () => {
  if (!form.province) {
    cities.value = [];
    districts.value = [];
    form.city = '';
    form.district = '';
    return;
  }
  try {
    const response = await axios.get(`/api/areas/cities/${form.province}`);
    cities.value = response.data;
    districts.value = [];
    form.city = '';
    form.district = '';
  } catch (error) {
    console.error('获取城市数据失败:', error);
  }
};

// 根据城市编码加载区县
const loadDistrictsByCity = async () => {
  if (!form.city) {
    districts.value = [];
    form.district = '';
    return;
  }
  try {
    const response = await axios.get(`/api/areas/districts/${form.city}`);
    districts.value = response.data;
    form.district = '';
  } catch (error) {
    console.error('获取区县数据失败:', error);
  }
};

// 组件挂载时获取所有省份
onMounted(() => {
  // 检查组件的 DOM 元素是否已经插入到页面中
  const appElement = document.getElementById('app');
  if (appElement) {
    console.log('组件已挂载到页面');
  }
  getProvinces();
});


</script>

<style scoped>
.image-preview {
  display: flex;
  flex-wrap: wrap;
  margin-top: 15px;
}
.el-checkbox {
  min-width: 100px;
  margin-left: 30px;
  margin-bottom: 5px;
}

/* 调整选择框间距 */
.el-form-item__content {
  display: flex;
  gap: 10px;
}
</style>