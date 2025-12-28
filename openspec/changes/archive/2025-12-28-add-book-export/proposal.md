# 变更：添加图书导出功能

## 为什么
管理员需要将图书数据导出为 Excel 文件，以便进行数据备份、数据分析和与其他系统集成。当前系统缺少此功能，管理员只能通过界面查看图书信息，无法批量导出。

## 变更内容
- 添加图书导出 API 接口（支持导出为 Excel 格式）
- 添加前端导出按钮和导出功能
- 支持按条件筛选导出（分类、状态等）
- 导出文件包含完整的图书信息（ID、ISBN、书名、作者、出版社、分类、价格、库存、状态等）
- 使用easy Excel实现

## 影响
- 受影响规范：book（图书管理）
- 受影响代码：
  - 后端：`BookController.java`、`BookService.java`、`BookServiceImpl.java`
  - 前端：`BookList.vue`、`book.js`（API）