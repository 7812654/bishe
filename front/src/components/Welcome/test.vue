<template>
  <div class="card" style="padding: 10px">
    <el-input style="width: 200px;margin-right: 5px" placeholder="请输入赛事场地名称查询">
      <template #prefix>
        <el-icon><Search/></el-icon>
      </template>
    </el-input>
    <el-button type="primary">查 询</el-button>
  </div>
  <!--添加赛事场地-->
  <div class="card" style="padding: 3px">
    <el-button @click="dialogFormVisible = true" type="primary"><el-icon><Edit /></el-icon>添加赛事场地</el-button>
    <el-dialog v-model="dialogFormVisible" title="添加赛事场地信息" width="650">
      <el-form :model="form" :rules="rules" ref="refForm">
        <!--1-->
        <el-form-item label="场地名称：" :label-width="formLabelWidth" style="font-weight: bold;">
          <el-input v-model="form.name" autocomplete="off" />
        </el-form-item>
        <!--2-->
        <el-form-item label="场地类型：" :label-width="formLabelWidth" style="font-weight: bold;">
          <el-select v-model="form.type" placeholder="请选择场地类型">
            <el-option label="室内场地" value="室内场地"/>
            <el-option label="室外场地" value="室外场地" />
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
        <el-form-item label="详细地址：" :label-width="formLabelWidth" style="font-weight: bold;">
          <el-input v-model="form.address" autocomplete="off" />
        </el-form-item>
        <!--5-->
        <el-form-item label="场地价格：" :label-width="formLabelWidth" style="font-weight: bold;" prop="price">
          <el-input v-model="form.price" autocomplete="off" placeholder="单位：元（只需填数字即可）"/>
        </el-form-item>
        <!--6-->
        <el-form-item label="容纳人数：" :label-width="formLabelWidth" style="font-weight: bold;" prop="peopleNum">
          <el-input v-model="form.peopleNum" autocomplete="off" placeholder="（只需填数字即可）"/>
        </el-form-item>
        <!--7-->
        <el-form-item label="场地介绍：" :label-width="formLabelWidth" style="font-weight: bold;">
          <el-input v-model="form.commend" autocomplete="off" />
        </el-form-item>

        <!--8多选框 -->
        <div class="divStyle" style="width: 550px;margin-left: 35px;height: 350px;">
          <div style="font-weight: bold;margin-bottom: 5px">请选择要添加的标签:</div>
          <br>&nbsp;&nbsp;场地设施
          <div style="margin: 5px; display: flex; flex-wrap: wrap; gap: 10px;">
            <el-checkbox-group v-model="form.facilities">
              <el-checkbox label="篮球架" border size="small" />
              <el-checkbox label="照明设备" border size="small" />
              <el-checkbox label="休息区" border size="small" />
              <el-checkbox label="计分牌" border size="small" />
            </el-checkbox-group>
          </div>
        </div>
        <!--9添加图片 -->
        <div class="divStyle" style="width: 550px;margin-left: 35px;height: 430px;">
          <div style="display: flex; align-items: center;">
            <el-button @click="openFileInput">添加场地照片</el-button>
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
  <!--赛事场地信息展示-->
  <div class="card" style="min-height: calc(100vh - 80px)">
    <el-table :data="venueList" stripe>
      <el-table-column label="序号" type="index"></el-table-column>
      <el-table-column label="ID" prop="id"></el-table-column>
      <el-table-column label="名称" prop="name"></el-table-column>
      <el-table-column label="图片">
        <template #default="{ row }">
          <el-image v-for="(image, index) in row.imageUrls" :key="index" :src="image" style="width: 50px; height: 50px; margin: 5px;"></el-image>
        </template>
      </el-table-column>
      <el-table-column label="场地类型" prop="type"></el-table-column>
      <el-table-column label="状态" prop="status"></el-table-column>
      <el-table-column label="操作">
        <template #default="{ row }">
          <el-button @click="editVenue(row)">编辑</el-button>
          <el-button @click="deleteVenue(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script lang="ts" setup>
import { Edit, Search } from "@element-plus/icons-vue";
import { reactive, ref, onMounted } from "vue";
import { ElForm, ElMessage, ElTable, ElTableColumn, ElImage, ElButton } from "element-plus";
import axios from "axios";

const dialogFormVisible = ref(false);
const formLabelWidth = ref("120px");


// 明确场地数据结构，确保包含 id 和 imageUrls
interface Venue {
  id: number;
  name: string;
  province: string;
  city: string;
  district: string;
  address: string;
  type: string;
  price: number;
  peopleNum: number;
  commend: string;
  facilities: string;
  imageUrls: string; // 假设存储为逗号分隔字符串
  status: string;
}

const form = reactive({
  id: 0,
  name: "",
  province: "",
  city: "",
  district: "",
  address: "",
  type: "",
  price: 0,
  peopleNum: 0,
  commend: "",
  facilities: "",
  imageUrls: "",
  status: "正常",
});

const provinces = ref([]);
const cities = ref([]);
const districts = ref([]);
const refForm = ref<ElForm>();
const validatePeopleNumber = (rule: any, value: any, callback: any) => {
  if (/^\d+$/.test(value)) {
    callback();
  } else {
    callback(new Error("只能输入数字"));
  }
};
const validatePrice = (rule: any, value: any, callback: any) => {
  if (/^\d+(\.\d{1,2})?$/.test(value)) {
    callback();
  } else {
    callback(new Error("只能输入精度为 2 的数字"));
  }
};
const rules = {
  peopleNum: [{ validator: validatePeopleNumber, trigger: ["blur", "change"] }],
  price: [{ validator: validatePrice, trigger: ["blur", "change"] }],
};
const fileInputRef = ref<HTMLInputElement | null>(null);
const imageUrls = ref<string[]>([]);
const maxNum = 4;
const venueList = ref<Venue[]>([]);

const save = () => {
  dialogFormVisible.value = false;
  form.imageUrls = imageUrls.value.join(","); // 保存时转为字符串
  refForm.value?.validate((valid) => {
    if (valid) {
      const formData = {
        id: form.id,
        name: form.name,
        province: form.province,
        city: form.city,
        district: form.district,
        address: form.address,
        type: form.type,
        price: parseFloat(form.price),
        peopleNum: parseInt(form.peopleNum),
        commend: form.commend,
        facilities: form.facilities,
        imageUrls: form.imageUrls,
        status: form.status,
      };

      if (form.id) {
        // 更新场地信息
        axios
            .put(`/api/admin/UpdateVenue/${form.id}`, formData, {
              headers: {
                "Content-Type": "application/json",
              },
            })
            .then((response) => {
              ElMessage.success(response.data.message || "更新成功！");
              const index = venueList.value.findIndex((item) => item.id === form.id);
              if (index !== -1) {
                venueList.value[index] = { ...formData, imageUrls: form.imageUrls.split(",") }; // 转回数组显示
              }
            })
            .catch((error) => {
              console.error("更新失败:", error);
              ElMessage.error("更新失败，请检查网络或输入内容！");
            });
      } else {
        // 添加新场地信息
        axios
            .post("/api/admin/AddVenue", formData, {
              headers: {
                "Content-Type": "application/json",
              },
            })
            .then((response) => {
              ElMessage.success(response.data.message || "保存成功！");
              const newId = response.data.id || (venueList.value.length > 0 ? venueList.value[venueList.value.length - 1].id + 1 : 1);
              const newItem = { ...formData, id: newId, imageUrls: form.imageUrls.split(",") }; // 转回数组显示
              venueList.value.push(newItem);
            })
            .catch((error) => {
              console.error("保存失败:", error);
              ElMessage.error("保存失败，请检查网络或输入内容！");
            });
      }

      // 清空表单
      form.id = 0;
      form.name = "";
      form.province = "";
      form.city = "";
      form.district = "";
      form.address = "";
      form.type = "";
      form.price = 0;
      form.peopleNum = 0;
      form.commend = "";
      form.facilities = "";
      form.imageUrls = "";
      form.status = "正常";
      imageUrls.value = [];
    }
  });
};

const cancel = () => {
  dialogFormVisible.value = false;
  // 清空表单
  form.id = 0;
  form.name = "";
  form.province = "";
  form.city = "";
  form.district = "";
  form.address = "";
  form.type = "";
  form.price = 0;
  form.peopleNum = 0;
  form.commend = "";
  form.facilities = "";
  form.imageUrls = "";
  form.status = "正常";
  imageUrls.value = [];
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
      ElMessage.warning("最多只能添加4张图片。");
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
      ElMessage.warning("由于最多只能添加4张图片，部分图片未被添加。");
    }
  }
};

const removeImage = (index: number) => {
  imageUrls.value.splice(index, 1);
};

// 获取所有省份
const getProvinces = async () => {
  try {
    const response = await axios.get("/api/areas/provinces");
    provinces.value = response.data;
  } catch (error) {
    console.error("获取省份数据失败:", error);
    ElMessage.error("获取省份数据失败，请稍后重试");
  }
};

// 根据省份编码加载城市
const loadCitiesByProvince = async () => {
  if (!form.province) {
    cities.value = [];
    districts.value = [];
    form.city = "";
    form.district = "";
    return;
  }
  try {
    const response = await axios.get(`/api/areas/cities/${form.province}`);
    cities.value = response.data;
    districts.value = [];
    form.city = "";
    form.district = "";
  } catch (error) {
    console.error("获取城市数据失败:", error);
  }
};

// 根据城市编码加载区县
const loadDistrictsByCity = async () => {
  if (!form.city) {
    districts.value = [];
    form.district = "";
    return;
  }
  try {
    const response = await axios.get(`/api/areas/districts/${form.city}`);
    districts.value = response.data;
    form.district = "";
  } catch (error) {
    console.error("获取区县数据失败:", error);
  }
};

const editVenue = (row: Venue) => {
  dialogFormVisible.value = true;
  form.id = row.id;
  form.name = row.name;
  form.type = row.type;
  form.province = row.province;
  form.city = row.city;
  form.district = row.district;
  form.address = row.address;
  form.price = row.price.toString();
  form.peopleNum = row.peopleNum.toString();
  form.commend = row.commend;
  form.facilities = row.facilities;
  form.imageUrls = row.imageUrls; // 赋值字符串
  form.status = row.status;
  imageUrls.value = row.imageUrls.split(","); // 转为数组显示
};

const deleteVenue = (id: number) => {
  axios
      .delete(`/api/admin/DeleteVenue/${id}`)
      .then(() => {
        ElMessage.success("删除成功！");
        const index = venueList.value.findIndex((item) => item.id === id);
        if (index !== -1) {
          venueList.value.splice(index, 1);
        }
      })
      .catch((error) => {
        console.error("删除失败:", error);
        ElMessage.error("删除失败，请检查网络！");
      });
};

// 组件挂载时获取所有省份及场地列表
onMounted(() => {
  const appElement = document.getElementById("app");
  if (appElement) {
    console.log("组件已挂载到页面");
  }
  getProvinces();
  // 获取场地列表
  axios
      .get("/api/admin/GetVenues")
      .then((response) => {
        venueList.value = response.data.map((item: Venue) => ({
          ...item,
          imageUrls: item.imageUrls.split(","), // 转为数组显示
        }));
      })
      .catch((error) => {
        console.error("获取场地列表失败:", error);
        ElMessage.error("获取场地列表失败，请稍后重试");
      });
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