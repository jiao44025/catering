<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="82px">
      <el-form-item label="订单流水号" prop="orderNo">
        <el-input v-model="queryParams.orderNo" placeholder="请输入单号" clearable @keyup.enter.native="handleQuery"/>
      </el-form-item>
      <el-form-item label="平台" prop="platform">
        <el-select v-model="queryParams.platform" placeholder="请选择" clearable>
          <el-option v-for="dict in dict.type.biz_platform" :key="dict.value" :label="dict.label" :value="dict.value"/>
        </el-select>
      </el-form-item>
      <el-form-item label="下单时间">
        <el-date-picker v-model="daterangeOrderTime" style="width: 240px" value-format="yyyy-MM-dd" type="daterange"
                        range-separator="-" start-placeholder="开始日期" end-placeholder="结束日期"></el-date-picker>
      </el-form-item>
      <el-form-item label="异常标记" prop="isAnomaly">
        <el-select v-model="queryParams.isAnomaly" placeholder="状态" clearable>
          <el-option v-for="dict in dict.type.biz_is_anomaly" :key="dict.value" :label="dict.label"
                     :value="dict.value"/>
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd"
                   v-hasPermi="['biz:order:add']">新增
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate"
                   v-hasPermi="['biz:order:edit']">修改
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete"
                   v-hasPermi="['biz:order:remove']">删除
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="info" plain icon="el-icon-upload2" size="mini" @click="handleImport"
                   v-hasPermi="['biz:order:import']">导入
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport"
                   v-hasPermi="['biz:order:export']">导出
        </el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

      <el-table v-loading="loading" :data="orderList" @selection-change="handleSelectionChange" ref="orderTable"
                row-key="orderId" stripe class="custom-table">
        <el-table-column type="selection" width="55" align="center"/>
        <el-table-column type="expand">
          <template slot-scope="props">
            <div class="sub-table-container">
              <div class="sub-title"><i class="el-icon-shopping-cart-2"></i> 订单消费明细</div>
              <el-table :data="props.row.bizOrderDetailList" size="mini" border>
                <el-table-column label="菜品名称" align="center" prop="dishName"/>
                <el-table-column label="单价" align="center" prop="actualPrice">
                  <template slot-scope="scope">￥{{ scope.row.actualPrice }}</template>
                </el-table-column>
                <el-table-column label="数量" align="center" prop="quantity"/>
                <el-table-column label="小计" align="center" prop="totalPrice">
                  <template slot-scope="scope">
                    <span style="color: #F56C6C; font-weight: bold;">￥{{ scope.row.totalPrice }}</span>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="ID" align="center" prop="orderId" width="80"/>
        <el-table-column label="订单流水号" align="center" prop="orderNo" min-width="150">
          <template slot-scope="scope">
            <el-link type="primary" :underline="false" @click="toggleRowExpansion(scope.row)" class="order-link">
              {{ scope.row.orderNo }}
            </el-link>
          </template>
        </el-table-column>
        <el-table-column label="平台" align="center" prop="platform">
          <template slot-scope="scope">
            <dict-tag :options="dict.type.biz_platform" :value="scope.row.platform"/>
          </template>
        </el-table-column>
        <el-table-column label="总金额" align="center" prop="totalAmount">
          <template slot-scope="scope"><span class="amount-text">￥{{ scope.row.totalAmount }}</span></template>
        </el-table-column>
        <el-table-column label="人数" align="center" prop="customerCount"/>
        <el-table-column label="下单时间" align="center" prop="orderTime" width="160">
          <template slot-scope="scope"><span>{{ parseTime(scope.row.orderTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" align="center" prop="isAnomaly">
          <template slot-scope="scope">
            <dict-tag :options="dict.type.biz_is_anomaly" :value="scope.row.isAnomaly"/>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
          <template slot-scope="scope">
            <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)"
                       v-hasPermi="['biz:order:edit']">修改
            </el-button>
            <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)"
                       v-hasPermi="['biz:order:remove']">删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize"
                  @pagination="getList"/>

      <el-dialog :title="title" :visible.sync="open" width="800px" append-to-body>
        <el-form ref="form" :model="form" :rules="rules" label-width="100px">
          <el-row>
            <el-col :span="12">
              <el-form-item label="流水号" prop="orderNo">
                <el-input v-model="form.orderNo" placeholder="请输入单号"/>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="平台" prop="platform">
                <el-select v-model="form.platform" placeholder="请选择" style="width: 100%">
                  <el-option v-for="dict in dict.type.biz_platform" :key="dict.value" :label="dict.label"
                             :value="dict.value"></el-option>
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row>
            <el-col :span="12">
              <el-form-item label="总金额" prop="totalAmount">
                <el-input v-model="form.totalAmount" placeholder="自动计算结果" readonly/>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="下单时间" prop="orderTime">
                <el-date-picker clearable v-model="form.orderTime" type="datetime" value-format="yyyy-MM-dd HH:mm:ss"
                                placeholder="选择时间" style="width: 100%"></el-date-picker>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row>
            <el-col :span="12">
              <el-form-item label="就餐人数" prop="customerCount">
                <el-input-number v-model="form.customerCount" :min="0" placeholder="人数" style="width: 100%"/>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="状态" prop="isAnomaly">
                <el-select v-model="form.isAnomaly" placeholder="请选择状态" style="width: 100%">
                  <el-option v-for="dict in dict.type.biz_is_anomaly" :key="dict.value" :label="dict.label"
                             :value="parseInt(dict.value)"></el-option>
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>

          <el-divider content-position="center">菜品明细清单</el-divider>
          <el-row :gutter="10" class="mb8">
            <el-col :span="1.5">
              <el-button type="primary" icon="el-icon-plus" size="mini" @click="handleAddBizOrderDetail">添加菜品
              </el-button>
            </el-col>
            <el-col :span="1.5">
              <el-button type="danger" icon="el-icon-delete" size="mini" @click="handleDeleteBizOrderDetail">删除菜品
              </el-button>
            </el-col>
          </el-row>

          <el-table :data="bizOrderDetailList" :row-class-name="rowBizOrderDetailIndex"
                    @selection-change="handleBizOrderDetailSelectionChange" ref="bizOrderDetail" border>
            <el-table-column type="selection" width="50" align="center"/>
            <el-table-column label="序号" align="center" prop="index" width="50"/>

            <el-table-column label="菜品名称" prop="dishId" width="200">
              <template slot-scope="scope">
                <el-select v-model="scope.row.dishId" filterable placeholder="请选择菜品" size="mini"
                           @change="handleDishSelectChange($event, scope.row)">
                  <el-option v-for="item in dishMenuOptions" :key="item.dishId" :label="item.dishName"
                             :value="item.dishId"></el-option>
                </el-select>
              </template>
            </el-table-column>

            <el-table-column label="单价" prop="actualPrice" width="120">
              <template slot-scope="scope">
                <el-input-number v-model="scope.row.actualPrice" :precision="2" :min="0" size="mini"
                                 style="width: 100%;" @change="calcRowTotal(scope.row)"/>
              </template>
            </el-table-column>

            <el-table-column label="数量" prop="quantity" width="120">
              <template slot-scope="scope">
                <el-input-number v-model="scope.row.quantity" :min="1" size="mini" style="width: 100%;"
                                 @change="calcRowTotal(scope.row)"/>
              </template>
            </el-table-column>

            <el-table-column label="小计" prop="totalPrice" width="120">
              <template slot-scope="scope">
                <el-input v-model="scope.row.totalPrice" readonly size="mini"/>
              </template>
            </el-table-column>
          </el-table>
        </el-form>
        <div slot="footer" class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </el-dialog>

      <el-dialog :title="upload.title" :visible.sync="upload.open" width="400px" append-to-body>
        <el-upload ref="upload" :limit="1" accept=".xlsx, .xls" :headers="upload.headers"
                   :action="upload.url + '?updateSupport=' + upload.updateSupport" :disabled="upload.isUploading"
                   :on-progress="handleFileUploadProgress" :on-success="handleFileSuccess" :auto-upload="false" drag>
          <i class="el-icon-upload"></i>
          <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
          <div class="el-upload__tip text-center" slot="tip">
            <div class="el-upload__tip" slot="tip">
              <el-checkbox v-model="upload.updateSupport"/>
              是否更新已经存在的订单数据
            </div>
            <span>仅允许导入xls、xlsx格式文件。</span>
            <el-link type="primary" :underline="false" style="font-size:12px;vertical-align: baseline;"
                     @click="importTemplate">下载模板
            </el-link>
          </div>
        </el-upload>
        <div slot="footer" class="dialog-footer">
          <el-button type="primary" @click="submitFileForm">确 定</el-button>
          <el-button @click="upload.open = false">取 消</el-button>
        </div>
      </el-dialog>
  </div>
</template>

<script>
import {listOrder, getOrder, delOrder, addOrder, updateOrder} from "@/api/biz/order"
import {getToken} from "@/utils/auth"
// 引入菜品接口
import {listDish} from "@/api/biz/dish"

export default {
  name: "Order",
  dicts: ['biz_is_anomaly', 'biz_platform', 'biz_data_source'],
  data() {
    return {
      loading: true,
      ids: [],
      checkedBizOrderDetail: [],
      single: true,
      multiple: true,
      showSearch: true,
      total: 0,
      orderList: [],
      bizOrderDetailList: [],
      dishMenuOptions: [], // 存储真实的菜品列表
      title: "",
      open: false,
      daterangeOrderTime: [],
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        orderNo: null,
        platform: null,
        isAnomaly: null,
      },
      form: {},
      rules: {
        orderNo: [{required: true, message: "流水号不能为空", trigger: "blur"}],
      },
      upload: {
        open: false,
        title: "",
        isUploading: false,
        updateSupport: 0,
        headers: {Authorization: "Bearer " + getToken()},
        url: process.env.VUE_APP_BASE_API + "/biz/order/importData"
      }
    }
  },
  created() {
    this.getList();
    this.getDishList(); // 页面初始化时调取菜品
  },
  methods: {
    /** 查询菜品下拉列表 */
    getDishList() {
      listDish({pageNum: 1, pageSize: 1000}).then(response => {
        this.dishMenuOptions = response.rows;
      });
    },
    /** 查询订单列表 */
    getList() {
      this.loading = true;
      this.queryParams.params = {};
      if (null != this.daterangeOrderTime && '' != this.daterangeOrderTime) {
        this.queryParams.params["beginOrderTime"] = this.daterangeOrderTime[0];
        this.queryParams.params["endOrderTime"] = this.daterangeOrderTime[1];
      }
      listOrder(this.queryParams).then(response => {
        this.orderList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    /** 选中菜品处理逻辑 */
    handleDishSelectChange(dishId, row) {
      const selectedDish = this.dishMenuOptions.find(item => item.dishId === dishId);
      if (selectedDish) {
        row.dishName = selectedDish.dishName;
        // 🚀 使用 unitPrice 绑定价格
        row.actualPrice = selectedDish.unitPrice;
        this.calcRowTotal(row);
      }
    },
    /** 计算行小计 */
    calcRowTotal(row) {
      if (row.actualPrice && row.quantity) {
        row.totalPrice = (parseFloat(row.actualPrice) * parseInt(row.quantity)).toFixed(2);
      } else {
        row.totalPrice = "0.00";
      }
      this.calcOrderTotal();
    },
    /** 计算订单总金额 */
    calcOrderTotal() {
      let total = 0;
      this.bizOrderDetailList.forEach(item => {
        if (item.totalPrice) {
          total += parseFloat(item.totalPrice);
        }
      });
      this.$set(this.form, 'totalAmount', total.toFixed(2));
    },
    // --- 以下为原有辅助方法 ---
    toggleRowExpansion(row) {
      this.$refs.orderTable.toggleRowExpansion(row);
    },
    cancel() {
      this.open = false;
      this.reset();
    },
    reset() {
      this.form = {
        orderId: null, orderNo: null, platform: null, totalAmount: null,
        customerCount: null, orderTime: null, dataSource: null, isAnomaly: null, createTime: null
      };
      this.bizOrderDetailList = [];
      this.resetForm("form");
    },
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    resetQuery() {
      this.daterangeOrderTime = [];
      this.resetForm("queryForm");
      this.handleQuery();
    },
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.orderId);
      this.single = selection.length !== 1;
      this.multiple = !selection.length;
    },
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "添加营业订单";
    },
    handleUpdate(row) {
      this.reset();
      const orderId = row.orderId || this.ids;
      getOrder(orderId).then(response => {
        this.form = response.data;
        this.bizOrderDetailList = response.data.bizOrderDetailList || [];
        this.open = true;
        this.title = "修改营业订单";
      });
    },
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          this.form.bizOrderDetailList = this.bizOrderDetailList;
          if (this.form.orderId != null) {
            updateOrder(this.form).then(response => {
              this.$modal.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addOrder(this.form).then(response => {
              this.$modal.msgSuccess("新增成功");
              this.open = false;
              this.getList();
            });
          }
        }
      });
    },
    handleDelete(row) {
      const orderIds = row.orderId || this.ids;
      this.$modal.confirm('是否确认删除订单？').then(function () {
        return delOrder(orderIds);
      }).then(() => {
        this.getList();
        this.$modal.msgSuccess("删除成功");
      }).catch(() => {
      });
    },
    rowBizOrderDetailIndex({row, rowIndex}) {
      row.index = rowIndex + 1;
    },
    handleAddBizOrderDetail() {
      let obj = {dishId: "", dishName: "", quantity: 1, actualPrice: 0, totalPrice: "0.00"};
      this.bizOrderDetailList.push(obj);
    },
    handleDeleteBizOrderDetail() {
      if (this.checkedBizOrderDetail.length == 0) {
        this.$modal.msgError("请先选择数据");
      } else {
        const checked = this.checkedBizOrderDetail;
        this.bizOrderDetailList = this.bizOrderDetailList.filter(item => checked.indexOf(item.index) == -1);
        this.calcOrderTotal();
      }
    },
    handleBizOrderDetailSelectionChange(selection) {
      this.checkedBizOrderDetail = selection.map(item => item.index);
    },
    handleExport() {
      this.download('biz/order/export', {...this.queryParams}, `order_${new Date().getTime()}.xlsx`);
    },
    importTemplate() {
      this.download('biz/order/importTemplate', {}, `order_template_${new Date().getTime()}.xlsx`);
    },
    handleImport() {
      this.upload.title = "订单数据导入";
      this.upload.open = true;
    },
    handleFileUploadProgress(event, file, fileList) {
      this.upload.isUploading = true;
    },
    handleFileSuccess(response, file, fileList) {
      this.upload.open = false;
      this.upload.isUploading = false;
      this.$refs.upload.clearFiles();
      this.$alert("<div style='overflow: auto;overflow-x: hidden;max-height: 70vh;padding: 10px 20px 0;'>" + response.msg + "</div>", "导入结果", {dangerouslyUseHTMLString: true});
      this.getList();
    },
    submitFileForm() {
      this.$refs.upload.submit();
    }
  }
}
</script>

<style scoped>
.sub-table-container {
  padding: 15px 40px;
  background-color: #fcfcfc;
}

.sub-title {
  font-size: 14px;
  font-weight: bold;
  color: #606266;
  margin-bottom: 10px;
}

.order-link {
  font-weight: bold;
  font-size: 14px;
}

.amount-text {
  color: #67C23A;
  font-weight: bold;
}

.custom-table >>> .el-table__expanded-cell {
  padding: 0 !important;
}
</style>
