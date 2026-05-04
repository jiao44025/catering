<template>
  <div class="app-container dashboard-container">
    <div class="filter-toolbar">
      <div class="toolbar-left">
        <h2 class="page-title">餐厅运营数据大盘</h2>
      </div>
      <el-form :inline="true" size="medium" class="filter-form">
        <el-form-item label="统计周期">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="yyyy-MM-dd"
            @change="handleQuery"
            unlink-panels
            class="custom-datepicker">
          </el-date-picker>
        </el-form-item>
        <el-form-item class="btn-group">
          <el-button class="btn-excel" icon="el-icon-download" @click="handleExportExcel" round>
            导出 Excel
          </el-button>
          <el-button
            class="btn-pdf"
            icon="el-icon-printer"
            @click="handleExportPdf"
            :loading="exportLoading"
            round>
            {{ exportLoading ? '正在生成...' : '生成 PDF 报表' }}
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-dialog
      :visible.sync="progressVisible"
      width="360px"
      :close-on-click-modal="false"
      :show-close="false"
      custom-class="minimal-dialog"
      center>
      <div class="progress-wrapper">
        <el-progress
          type="circle"
          :percentage="exportProgress"
          :stroke-width="8"
          :color="progressColors"
          :status="exportProgress === 100 ? 'success' : ''">
        </el-progress>
        <div class="progress-text">{{ progressStatusText }}</div>
      </div>
    </el-dialog>

    <div id="pdf-export-content" class="report-content">
      <div class="pdf-only-header">
        <h1>智慧餐饮运营分析年度决算报表</h1>
        <p>统计时间: {{ pdfTimeRange }}</p>
      </div>

      <el-row :gutter="24">
        <el-col :span="24" class="chart-col">
          <el-card shadow="never" class="fusion-card trend-card">
            <div slot="header" class="card-header">
              <div class="header-left">
                <div class="icon-bg"><i class="el-icon-data-line header-icon"></i></div>
                <span class="card-title">营收与客流关联趋势</span>
              </div>
              <div class="header-right">
                <el-tooltip content="鼠标滚动可缩放，按住可拖拽" placement="top">
                  <i class="el-icon-info-outline tips-icon"></i>
                </el-tooltip>
              </div>
            </div>
            <div class="chart-wrapper">
              <div ref="trendChart" style="height: 440px; width: 100%;"/>
            </div>
          </el-card>
        </el-col>

        <el-col :span="15" class="chart-col">
          <el-card shadow="never" class="fusion-card dish-card">
            <div slot="header" class="card-header">
              <div class="header-left">
                <div class="icon-bg"><i class="el-icon-trophy header-icon"></i></div>
                <span class="card-title">TOP 10 热销菜品排行</span>
              </div>
            </div>
            <div class="chart-wrapper">
              <div ref="dishChart" style="height: 400px; width: 100%;"/>
            </div>
          </el-card>
        </el-col>

        <el-col :span="9" class="chart-col">
          <el-card shadow="never" class="fusion-card pie-card">
            <div slot="header" class="card-header">
              <div class="header-left">
                <div class="icon-bg"><i class="el-icon-pie-chart header-icon"></i></div>
                <span class="card-title">营业时段客流分布</span>
              </div>
            </div>
            <div class="chart-wrapper">
              <div class="pie-total-center">
                <div class="total-label">总客流</div>
                <div class="total-value">{{ totalHeadcount }}</div>
                <div class="total-unit">人</div>
              </div>
              <div ref="flowPieChart" style="height: 400px; width: 100%;"/>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script>
import * as echarts from 'echarts';
// 假设的API引入，保持原样
import {getFlowPeak, getRevenueTrend} from "@/api/biz/analysis";
import {getHotDishStat, getExportProgress, submitExportTask} from "@/api/biz/order";

// 替换为更符合现代审美的柔和色系，主色调围绕绿色和辅色调
const CHART_COLORS = [
  ['#a7f3d0', '#10b981', '#059669'], // 智慧绿
  ['#bae6fd', '#0ea5e9', '#0284c7'], // 科技蓝
  ['#fef08a', '#eab308', '#ca8a04'], // 活力黄
  ['#fbcfe8', '#f43f5e', '#e11d48'], // 热点红
  ['#e9d5ff', '#a855f7', '#7e22ce'], // 优雅紫
];

export default {
  name: "BizAnalysis",
  data() {
    return {
      dateRange: [],
      totalHeadcount: 0,
      trendChartInstance: null,
      dishChartInstance: null,
      flowPieChartInstance: null,
      exportLoading: false,
      progressVisible: false,
      exportProgress: 0,
      progressStatusText: "正在准备数据...",
      timer: null,
      progressColors: [
        {color: '#f56c6c', percentage: 20},
        {color: '#e6a23c', percentage: 40},
        {color: '#5cb87a', percentage: 60},
        {color: '#10b981', percentage: 80},
        {color: '#059669', percentage: 100}
      ]
    };
  },
  computed: {
    pdfTimeRange() {
      if (this.dateRange && this.dateRange.length === 2) {
        return `${this.dateRange[0]} 至 ${this.dateRange[1]}`;
      }
      return new Date().toLocaleDateString();
    }
  },
  mounted() {
    const end = new Date();
    const start = new Date();
    start.setTime(start.getTime() - 3600 * 1000 * 24 * 30);
    this.dateRange = [this.formatDate(start), this.formatDate(end)];

    this.$nextTick(() => {
      this.initCharts();
      this.handleQuery();
      window.addEventListener('resize', this.resizeCharts);
    });
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.resizeCharts);
    this.clearTimer();
    if (this.trendChartInstance) this.trendChartInstance.dispose();
    if (this.dishChartInstance) this.dishChartInstance.dispose();
    if (this.flowPieChartInstance) this.flowPieChartInstance.dispose();
  },
  methods: {
    formatDate(date) {
      return date.toISOString().split('T')[0];
    },
    initCharts() {
      this.trendChartInstance = echarts.init(this.$refs.trendChart);
      this.dishChartInstance = echarts.init(this.$refs.dishChart);
      this.flowPieChartInstance = echarts.init(this.$refs.flowPieChart);
    },
    resizeCharts() {
      this.trendChartInstance && this.trendChartInstance.resize();
      this.dishChartInstance && this.dishChartInstance.resize();
      this.flowPieChartInstance && this.flowPieChartInstance.resize();
    },
    getQueryParams(type) {
      let params = {};
      if (this.dateRange && this.dateRange.length === 2) {
        params.startDate = this.dateRange[0];
        params.endDate = this.dateRange[1];
      }
      if (type) params.type = type;
      return params;
    },
    handleQuery() {
      this.loadTrendData();
      this.loadDishData();
      this.loadFlowData();
    },

    handleExportExcel() {
      this.download('/biz/order/exportExcel', {
        ...this.getQueryParams()
      }, `营业报表_${new Date().getTime()}.xlsx`);
    },

    /** ⭐ 彻底修复截图偏移与截断 ⭐ */
    handleExportPdf() {
      if (!window.html2pdf) {
        this.$message.error('PDF导出库尚未加载，请检查网络连接');
        return;
      }

      this.exportLoading = true;
      const element = document.getElementById('pdf-export-content');

      const originalStyles = {
        width: element.style.width,
        maxWidth: element.style.maxWidth,
        margin: element.style.margin,
        padding: element.style.padding,
        boxSizing: element.style.boxSizing
      };

      element.classList.add('is-exporting');
      element.style.boxSizing = 'border-box';
      element.style.width = '1000px';
      element.style.maxWidth = '1000px';
      element.style.margin = '0';
      element.style.padding = '40px 30px';

      this.resizeCharts();

      let timeStr = new Date().toLocaleDateString().replace(/\//g, '-');
      if (this.dateRange && this.dateRange.length === 2) {
        timeStr = `${this.dateRange[0]}至${this.dateRange[1]}`;
      }

      const opt = {
        margin: [10, 5, 10, 5],
        filename: `餐厅运营分析报表_${timeStr}.pdf`,
        image: {type: 'jpeg', quality: 1},
        html2canvas: {
          scale: 2,
          useCORS: true,
          width: 1000,
          windowWidth: 1000,
          scrollX: 0,
          scrollY: 0,
        },
        jsPDF: {unit: 'mm', format: 'a4', orientation: 'portrait'}
      };

      setTimeout(() => {
        window.html2pdf().set(opt).from(element).save().then(() => {
          finalize();
          this.$message.success('报表导出成功');
        }).catch(err => {
          finalize();
          console.error(err);
          this.$message.error('导出失败，请重试');
        });
      }, 700);

      const finalize = () => {
        Object.assign(element.style, originalStyles);
        element.classList.remove('is-exporting');
        this.resizeCharts();
        this.exportLoading = false;
      }
    },

    loadTrendData() {
      getRevenueTrend(this.getQueryParams()).then(response => {
        const data = response.data || [];
        const xData = data.map(item => item.statDate);
        const revenueData = data.map(item => item.totalRevenue);
        const flowData = data.map(item => item.totalFlow);

        const option = {
          color: ['#10b981', '#0ea5e9'], // 主题绿 + 科技蓝
          tooltip: {
            trigger: 'axis',
            backgroundColor: 'rgba(255, 255, 255, 0.95)',
            borderColor: '#e2e8f0',
            textStyle: {color: '#1d2129'},
            axisPointer: {type: 'cross', label: {backgroundColor: '#1d2129'}}
          },
          legend: {
            data: ['总营收(元)', '总客流(人)'],
            top: '0%',
            right: 'center',
            textStyle: {color: '#86909c', fontSize: 13}
          },
          grid: {
            top: '12%', left: '3%', right: '10%', bottom: '10%', containLabel: true
          },
          xAxis: {
            type: 'category',
            boundaryGap: false,
            data: xData,
            axisLine: {lineStyle: {color: '#e2e8f0'}},
            axisLabel: {color: '#86909c'}
          },
          yAxis: [
            {
              type: 'value',
              name: '营收 (元)',
              nameTextStyle: {color: '#10b981'},
              splitLine: {lineStyle: {type: 'dashed', color: '#f2f3f5'}},
              axisLabel: {color: '#10b981'}
            },
            {
              type: 'value',
              name: '客流 (人)',
              nameTextStyle: {color: '#0ea5e9'},
              position: 'right',
              splitLine: {show: false},
              axisLabel: {color: '#0ea5e9'}
            }
          ],
          dataZoom: [{type: 'inside', start: 0, end: 100}, {
            type: 'slider',
            height: 16,
            bottom: 0,
            borderColor: 'transparent',
            backgroundColor: '#f2f3f5',
            fillerColor: 'rgba(16, 185, 129, 0.15)',
            handleStyle: {color: '#10b981'},
            textStyle: {color: '#86909c'}
          }],
          series: [
            {
              name: '总营收(元)',
              type: 'line',
              smooth: true,
              symbol: 'circle',
              symbolSize: 6,
              showSymbol: false,
              lineStyle: {width: 4},
              areaStyle: {
                color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                  {offset: 0, color: 'rgba(16, 185, 129, 0.4)'},
                  {offset: 1, color: 'rgba(16, 185, 129, 0.01)'}
                ])
              },
              data: revenueData
            },
            {
              name: '总客流(人)',
              type: 'line',
              smooth: true,
              yAxisIndex: 1,
              symbol: 'circle',
              symbolSize: 6,
              showSymbol: false,
              lineStyle: {width: 4},
              areaStyle: {
                color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                  {offset: 0, color: 'rgba(14, 165, 233, 0.3)'},
                  {offset: 1, color: 'rgba(14, 165, 233, 0.01)'}
                ])
              },
              data: flowData
            }
          ]
        };
        this.trendChartInstance.setOption(option);
      });
    },
    loadDishData() {
      getHotDishStat(this.getQueryParams('hot')).then(response => {
        const data = response.data || [];
        data.sort((a, b) => b.value - a.value);
        const xData = data.map(item => item.name);
        const yData = data.map(item => item.value);

        const option = {
          grid: {top: '12%', left: '1%', right: '1%', bottom: '8%', containLabel: true},
          tooltip: {
            trigger: 'axis',
            axisPointer: {type: 'shadow'},
            backgroundColor: 'rgba(255, 255, 255, 0.95)',
            borderColor: '#e2e8f0',
            textStyle: {color: '#1d2129'}
          },
          xAxis: {
            type: 'category',
            data: xData,
            axisTick: {show: false},
            axisLine: {lineStyle: {color: '#e2e8f0'}},
            axisLabel: {interval: 0, rotate: 25, color: '#4e5969', fontSize: 12}
          },
          yAxis: {
            type: 'value',
            name: '销量 (份)',
            nameTextStyle: {color: '#86909c'},
            splitLine: {lineStyle: {type: 'dashed', color: '#f2f3f5'}},
            axisLabel: {color: '#86909c'}
          },
          series: [{
            name: '销量',
            type: 'bar',
            barWidth: '35%',
            itemStyle: {
              // 保留圆角，去掉渐变，使用柔和的纯色智慧绿
              borderRadius: [6, 6, 0, 0],
              color: '#2c9678'
            },
            emphasis: {
              itemStyle: {
                // 鼠标悬浮时颜色稍微加深，提供柔和的交互反馈
                color: '#2c9678'
              }
            },
            data: yData,
            label: {
              show: true,
              position: 'top',
              color: '#10b981',
              fontWeight: 'bold',
              fontSize: 13
            }
          }]
        };
        this.dishChartInstance.setOption(option);
      });
    },
    loadFlowData() {
      getFlowPeak(this.getQueryParams()).then(response => {
        const data = response.data || [];
        const pieData = data.map(item => ({name: item.mealPeriod, value: item.totalHeadcount}));

        this.totalHeadcount = pieData.reduce((sum, item) => sum + item.value, 0);

        const option = {
          color: CHART_COLORS.map(c => c[1]), // 取每个色系的中间色
          tooltip: {
            trigger: 'item',
            backgroundColor: 'rgba(255, 255, 255, 0.95)',
            borderColor: '#e2e8f0',
            textStyle: {color: '#1d2129'},
            formatter: '{b}: <b>{c}人</b> ({d}%)'
          },
          legend: {
            orient: 'vertical',
            right: '5%',
            top: 'center',
            itemWidth: 10,
            itemHeight: 10,
            itemGap: 24,
            textStyle: {color: '#4e5969', fontSize: 13},
            formatter: (name) => {
              const item = pieData.find(d => d.name === name);
              return `${name}   ${item ? item.value : 0}人`;
            }
          },
          series: [{
            name: '客流分布',
            type: 'pie',
            // ⭐ 优化点 1：调整圆环内外径比例，把环变细，给中间留出巨大的呼吸空间
            radius: ['60%', '80%'],
            center: ['35%', '50%'],
            avoidLabelOverlap: false,
            itemStyle: {
              borderRadius: 6,
              borderColor: '#fff',
              borderWidth: 3
            },
            // ⭐ 优化点 2：彻底关闭饼图自带的文字，防止和 HTML 重叠
            label: {show: false},
            emphasis: {
              label: {
                show: false, // ⭐ 核心修复：绝对禁止悬浮文字挤在中间
              },
              itemStyle: {
                shadowBlur: 15,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.1)'
              }
            },
            labelLine: {show: false},
            data: pieData
          }]
        };
        this.flowPieChartInstance.setOption(option);
      });
    },

    handleBatchExport() {
      const ids = [1, 2, 3];
      submitExportTask(ids).then(res => {
        this.progressVisible = true;
        this.exportProgress = 0;
        this.progressStatusText = "任务已提交，后台处理中...";
        this.startProgressPolling(res.msg);
      });
    },
    startProgressPolling(taskId) {
      this.clearTimer();
      this.timer = setInterval(() => {
        getExportProgress(taskId).then(res => {
          this.exportProgress = res.data;
          if (this.exportProgress >= 100) {
            this.progressStatusText = "导出成功！正在下载...";
            this.clearTimer();
            setTimeout(() => {
              this.progressVisible = false;
            }, 1000);
          } else if (this.exportProgress === -1) {
            this.clearTimer();
            this.$message.error("导出失败，请重试");
            this.progressVisible = false;
          }
        });
      }, 800);
    },
    clearTimer() {
      if (this.timer) {
        clearInterval(this.timer);
        this.timer = null;
      }
    },
  }
};
</script>

<style scoped lang="scss">
.dashboard-container {
  padding: 24px;
  background-color: #f4f5f7; /* 与首页统一的柔和后台底色 */
  min-height: calc(100vh - 84px);
  color: #1d2129;
}

.filter-toolbar {
  background: white;
  margin-bottom: 24px;
  padding: 16px 24px;
  border-radius: 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.02);

  .page-title {
    margin: 0;
    font-size: 20px;
    font-weight: 600;
    color: #1d2129;
    letter-spacing: 1px;
  }

  .filter-form {
    display: flex;
    align-items: center;
  }

  .el-form-item {
    margin-bottom: 0;
    margin-right: 16px;
  }

  ::v-deep .el-form-item__label {
    font-weight: 500;
    color: #4e5969;
  }

  /* 优化时间选择器样式 */
  ::v-deep .el-range-editor.el-input__inner {
    border-radius: 8px;
    border-color: #e5e6eb;
    background-color: #f2f3f5;
    transition: all 0.3s;

    &.is-active, &:hover {
      border-color: #10b981;
      background-color: white;
      box-shadow: 0 0 0 2px rgba(16, 185, 129, 0.1);
    }
  }

  .btn-group {
    margin-right: 0;
  }

  /* Excel按钮 - 清爽风 */
  .btn-excel {
    background-color: white;
    color: #1d2129;
    border: 1px solid #e5e6eb;
    transition: all 0.3s;

    &:hover {
      color: #10b981;
      border-color: #10b981;
      background-color: rgba(16, 185, 129, 0.05);
      transform: translateY(-1px);
    }
  }

  /* PDF按钮 - 智慧绿主色调 */
  .btn-pdf {
    background-color: #10b981;
    color: white;
    border: none;
    transition: all 0.3s;

    &:hover {
      background-color: #059669;
      box-shadow: 0 8px 16px rgba(16, 185, 129, 0.25);
      transform: translateY(-1px);
    }
  }
}

::v-deep .minimal-dialog {
  border-radius: 20px;
  box-shadow: 0 16px 40px rgba(0, 0, 0, 0.1);

  .el-dialog__header {
    display: none;
  }

  .el-dialog__body {
    padding: 40px 30px;
  }

  .progress-wrapper {
    text-align: center;

    .progress-text {
      margin-top: 24px;
      font-size: 15px;
      color: #4e5969;
      font-weight: 500;
    }
  }
}

.report-content {
  background-color: transparent;
  overflow: hidden;
  transition: all 0.3s;

  &.is-exporting {
    background-color: #ffffff;

    .pdf-only-header {
      display: block;
    }

    .fusion-card {
      box-shadow: none !important;
      border: 1px solid #f2f3f5;
    }

    ::v-deep .el-card__header {
      background-color: #f8fafc;
    }
  }
}

.pdf-only-header {
  display: none;
  text-align: center;
  padding-bottom: 30px;
  border-bottom: 2px solid #10b981; /* 绿线下划线 */
  margin-bottom: 30px;

  h1 {
    font-size: 32px;
    color: #1d2129;
    margin: 0 0 12px 0;
    font-weight: 600;
  }

  p {
    font-size: 15px;
    color: #86909c;
    margin: 0;
  }
}

.chart-col {
  margin-bottom: 24px;
}

.fusion-card {
  border: none;
  border-radius: 16px;
  background-color: white;
  transition: all 0.3s cubic-bezier(0.2, 0.8, 0.2, 1);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.02) !important;

  &:hover {
    box-shadow: 0 12px 32px rgba(0, 0, 0, 0.06) !important;
    transform: translateY(-2px);
  }

  ::v-deep .el-card__header {
    border-bottom: 1px solid #f2f3f5;
    padding: 18px 24px;
  }

  ::v-deep .el-card__body {
    padding: 24px;
  }
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;

  .header-left {
    display: flex;
    align-items: center;
  }

  .icon-bg {
    width: 32px;
    height: 32px;
    background-color: rgba(16, 185, 129, 0.1);
    border-radius: 8px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 12px;
  }

  .header-icon {
    font-size: 18px;
    color: #10b981; /* 统一绿色Icon */
  }

  .card-title {
    font-size: 16px;
    font-weight: 600;
    color: #1d2129;
    letter-spacing: 0.5px;
  }

  .tips-icon {
    color: #c9cdd4;
    font-size: 18px;
    cursor: help;
    transition: color 0.3s;

    &:hover {
      color: #10b981;
    }
  }
}

.chart-wrapper {
  position: relative;

  .pie-total-center {
    position: absolute;
    top: 50%;
    left: 35%; /* 注意：这里必须和 Echarts 的 center: ['35%', '50%'] 保持完全一致 */
    transform: translate(-50%, -50%);
    text-align: center;
    pointer-events: none; /* 让鼠标穿透这个 div，不影响底层饼图的悬浮交互 */
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;

    .total-label {
      font-size: 14px;
      color: #86909c;
      margin-bottom: 6px; /* 拉开一点间距，不拥挤 */
      letter-spacing: 1px;
    }

    .total-value {
      font-size: 34px; /* 数字可以稍微放大一点显大气 */
      font-weight: 600;
      color: #1d2129;
      line-height: 1.1;
      font-family: "Helvetica Neue", Helvetica, "PingFang SC", sans-serif;
    }

    .total-unit {
      font-size: 12px;
      color: #86909c;
      margin-top: 4px;
    }
  }
}
</style>
