// 定义组件示例与 API 描述
interface ApiGroup {
  title: string
  rows: [string, string, string, string][]
}
interface GuideSection {
  id: string
  title: string
  name: string
  description: string
  exampleLabel: string
  code: string
  api: ApiGroup[]
}

export const sections: GuideSection[] = [
  {
    id: 'form', title: '表单', name: 'MForm / MFormItem',
    description: '组织字段和校验提示, 反馈区域预留空间避免布局跳动。', exampleLabel: '字段校验与反馈',
    code: `<MForm ref="formRef" :model="form" :rules="rules">\n  <MFormItem label="实例名称" path="name"><MInput v-model="form.name" /></MFormItem>\n</MForm>`,
    api: [
      { title: 'MForm 属性', rows: [
        ['model', 'object', '必填', '表单数据'], ['rules', 'MFormRules', '—', '按字段名定义校验规则'],
        ['labelPlacement', "'top' | 'left'", "'top'", '标签位置'], ['labelWidth', 'number | string', '—', '左侧标签宽度'],
        ['disabled', 'boolean', 'false', '禁用表单内支持的控件']
      ] },
      { title: 'MForm 方法', rows: [
        ['validate', '() => Promise<MFormResult>', '—', '校验所有已注册字段'],
        ['validateField', '(path: string) => Promise<MFormResult>', '—', '校验指定字段'],
        ['clearValidate', '(path?: string) => void', '—', '清除校验提示']
      ] },
      { title: 'MFormItem 属性和插槽', rows: [
        ['label / path', 'string', '—', '字段标题 / 数据字段名'], ['required', 'boolean', '—', '覆盖必填标记'],
        ['default / label / feedback', 'slot', '—', '字段控件 / 标题 / 反馈内容']
      ] },
      { title: 'MFormRule', rows: [
        ['required / min / max', 'boolean / number', '—', '必填和长度限制'], ['message', 'string', '—', '校验失败提示'],
        ['trigger', "'blur' | 'change' | 数组", '—', '交互校验时机, 不设置时均触发'],
        ['validator', '(value, model) => boolean | string | void | Promise', '—', '自定义同步或异步校验']
      ] }
    ]
  },
  {
    id: 'spin', title: '加载', name: 'MSpin',
    description: '展示耗时不确定的加载状态, 支持覆盖内容。', exampleLabel: '尺寸、提示与遮罩',
    code: `<MSpin tip="正在加载" />\n<MSpin :spinning="isLoading" tip="正在刷新"><Content /></MSpin>`,
    api: [
      { title: '属性', rows: [
        ['spinning', 'boolean', 'true', '是否显示加载状态'],
        ['size', "'small' | 'medium' | 'large'", "'medium'", '加载图标尺寸'],
        ['tip', 'string', "''", '加载提示文字'],
        ['delay', 'number', '0', '延迟显示时间, 单位毫秒'],
        ['fill', 'boolean', 'false', '包裹内容时撑满可用高度']
      ] },
      { title: '插槽', rows: [
        ['default', 'slot', '—', '需要遮罩的内容'],
        ['indicator', 'slot', '—', '自定义加载图标']
      ] }
    ]
  },
  {
    id: 'progress', title: '进度条', name: 'MProgress',
    description: '展示确定数值的进度，支持标题、自定义文字和语义颜色。', exampleLabel: '数值、尺寸、状态与主题',
    code: `<MProgress :value="3" :max="4"><template #title>内存占用</template></MProgress>`,
    api: [
      { title: '属性', rows: [
        ['value', 'number', '0', '当前值，非有限数按 0 计算'],
        ['max', 'number', '100', '总值，非有限数或不大于 0 时不计算百分比'],
        ['type', "'primary' | 'success' | 'warning' | 'error'", "'primary'", '进度颜色'],
        ['size', "'small' | 'medium'", "'medium'", '进度条高度'],
        ['showText', 'boolean', 'true', '显示右侧文字']
      ] },
      { title: '插槽', rows: [
        ['title', 'slot', '—', '左侧标题'],
        ['text', '{ value: number; max: number; percent: number | null }', '—', '右侧文字，percent 已限制在 0–100']
      ] }
    ]
  },
  {
    id: 'tag', title: '标签', name: 'MTag',
    description: '展示简短分类或状态文字，支持前置内容。', exampleLabel: '类型、图标、截断与主题',
    code: `<MTag>Paper</MTag>\n<MTag type="success">已启用</MTag>`,
    api: [
      { title: '属性', rows: [['type', "'default' | 'primary' | 'success' | 'warning' | 'error' | 'info'", "'default'", '标签语义类型']] },
      { title: '插槽', rows: [['default', 'slot', '—', '标签内容'], ['prefix', 'slot', '—', '前置图标或内容']] }
    ]
  },
  {
    id: 'statusIndicator', title: '状态指示灯', name: 'StatusIndicator',
    description: '使用状态颜色和文字展示当前状态。', exampleLabel: '状态颜色与动效',
    code: `<StatusIndicator status="success">运行中</StatusIndicator>`,
    api: [
      { title: '属性', rows: [
        ['status', "'success' | 'warning' | 'error' | 'gray'", "'gray'", '指示灯颜色'],
        ['motion', "'none' | 'breath' | 'pulse'", "'none'", '指示灯动效']
      ] },
      { title: '插槽', rows: [['default', 'slot', '—', '状态文字']] }
    ]
  },
  {
    id: 'card', title: '卡片', name: 'MCard',
    description: '组织标题、内容和操作区域，支持透明外观。', exampleLabel: '默认和透明外观',
    code: `<MCard title="卡片标题" transparent>卡片内容</MCard>`,
    api: [
      { title: '属性', rows: [
        ['title', 'string', '—', '卡片标题'],
        ['icon', 'IconNode', '—', '标题图标'],
        ['transparent', 'boolean', 'false', '背景透明并移除边框']
      ] },
      { title: '插槽', rows: [
        ['default', 'slot', '—', '卡片内容'],
        ['actions / footer', 'slot', '—', '标题操作 / 底部内容']
      ] }
    ]
  },
  {
    id: 'input',
    title: '输入框',
    name: 'MInput',
    description: '输入单行文本，支持前后缀和错误状态。',
    exampleLabel: '尺寸、状态与前后缀',
    code: `<MInput v-model="name" placeholder="输入实例名称" />`,
    api: [
      { title: '属性', rows: [
        ['modelValue / v-model', 'string', "''", '当前输入值'],
        ['type', "'text' | 'password'", "'text'", '输入类型，密码类型支持切换显示'],
        ['size', "'small' | 'medium' | 'large'", "'medium'", '输入框尺寸'],
        ['width', 'number | string', "'100%'", '输入框宽度，数字按像素处理'],
        ['placeholder', 'string', "''", '占位文字'],
        ['disabled / readonly', 'boolean', 'false', '禁用或只读'],
        ['status', "'error'", '—', '错误状态'],
        ['原生属性', 'input attributes', '—', '透传至内部输入框，class 和 style 应用于容器']
      ] },
      { title: '事件', rows: [
        ['update:modelValue', '(value: string)', '—', '输入时更新值'],
        ['change', '(value: string)', '—', '原生 change 触发时触发'],
        ['focus / blur', '(event: FocusEvent)', '—', '输入框获得或失去焦点时触发']
      ] },
      { title: '插槽与方法', rows: [
        ['prefix / suffix', 'slot', '—', '输入区前置 / 后置内容'],
        ['focus / blur / select', '() => void', '—', '操作内部输入框']
      ] }
    ]
  },
  {
    id: 'select', title: '选择器', name: 'MSelect',
    description: '从下拉选项中选择一个值，支持自定义前缀。', exampleLabel: '尺寸、状态、前缀与空选项',
    code: `<MSelect v-model="serverType" :options="options" :width="240" />`,
    api: [
      { title: '属性', rows: [
        ['modelValue / v-model', 'string | number | null', 'null', '当前值，无匹配项时显示占位文字'],
        ['options', 'readonly MSelectOption[]', '必填', '选项列表，value 必须唯一'],
        ['placeholder', 'string', "'请选择'", '未选择时的提示'],
        ['size', "'small' | 'medium' | 'large'", "'medium'", '控件尺寸'],
        ['width', 'number | string', "'100%'", '控件宽度，数字按像素处理'],
        ['disabled', 'boolean', 'false', '禁用整个控件'], ['status', "'error'", '—', '错误状态'],
        ['open / v-model:open', 'boolean', '—', '受控展开状态']
      ] },
      { title: 'MSelectOption', rows: [
        ['value', 'string | number', '必填', '唯一选项值'], ['label', 'string', '必填', '显示文字'],
        ['disabled', 'boolean', 'false', '禁用当前选项']
      ] },
      { title: '事件与插槽', rows: [
        ['change / update:modelValue', '(value: string | number)', '—', '选择不同可用项时触发'],
        ['update:open', '(open: boolean)', '—', '请求改变展开状态'], ['prefix', 'slot', '—', '自定义前缀内容'],
        ['option', '{ option: MSelectOption; selected: boolean }', '—', '自定义选项内容']
      ] }
    ]
  },
  {
    id: 'segmented',
    title: '分段控制器',
    name: 'MSegmented',
    description: '在互斥选项之间切换，选中底板通过滑块动效平滑跟随。',
    exampleLabel: '图标、尺寸、禁用与撑满布局',
    code: `<MSegmented v-model="status" :options="['全部', '运行中', '已停止']" />`,
    api: [
      {
        title: '属性',
        rows: [
          ['modelValue / v-model', 'string | number', '—', '当前选中值，无匹配项时不显示选中底板'],
          ['options', 'readonly (string | number | MSegmentedOption)[]', '必填', '选项列表，value 在列表中保持唯一'],
          ['size', "'small' | 'medium' | 'large'", "'medium'", '控件尺寸'],
          ['disabled', 'boolean', 'false', '禁用整个控件'],
          ['block', 'boolean', 'false', '撑满容器并均分选项宽度']
        ]
      },
      {
        title: 'MSegmentedOption',
        rows: [
          ['value', 'string | number', '必填', '选项值'],
          ['label', 'string', '必填', '选项文字'],
          ['icon', 'IconNode', '—', '可选图标'],
          ['disabled', 'boolean', 'false', '禁用当前选项']
        ]
      },
      { title: '事件', rows: [['change', '(value: string | number) => void', '—', '点击其他可用项时触发，受控值由调用方更新']] },
      { title: '插槽', rows: [['option', '{ option: MSegmentedOption; selected: boolean }', '—', '自定义选项内容']] }
    ]
  },
  {
    id: 'modal', title: '模态框', name: 'useModal',
    description: '通过函数挂载自定义内容，业务组件负责卡片和操作。', exampleLabel: '函数式打开模态框',
    code: `modal.open({ content: ({ close, success }) => h(ModalContent, { onCancel: close, onSuccess: success }) })`,
    api: [
      { title: 'ModalOptions', rows: [
        ['content', '(context: ModalRenderContext) => VNodeChild', '必填', '渲染模态框内容'],
        ['trigger', 'HTMLElement', '—', '动效来源和上方定位的参考元素'],
        ['mask', 'boolean', 'true', '显示遮罩并阻止背景点击'],
        ['positionAbove', 'boolean', 'false', '相对触发元素上方定位，空间不足时自动翻转'],
        ['onSuccess', '() => void', '—', '内容调用 success 时触发'],
        ['onClose', '() => void', '—', '关闭并卸载后触发']
      ] },
      { title: '操作', rows: [
        ['close', '() => void', '—', '关闭当前模态框'],
        ['success', '() => void', '—', '触发成功回调并关闭，仅内容渲染上下文提供']
      ] }
    ]
  },
  {
    id: 'message',
    title: '消息提示',
    name: 'useMessage',
    description: '在页面顶部反馈操作结果，多条消息堆叠并可悬浮展开。',
    exampleLabel: '点击按钮发送消息',
    code: `const message = useMessage()\n\nmessage.success('保存成功')\nmessage.warning({ content: '连接不稳定', duration: 0, closable: true })`,
    api: [
      {
        title: '方法',
        rows: [
          ['open', '(options: MessageOptions) => MessageHandle', '—', '显示消息'],
          [
            'success / info / warning / error',
            '(input: string | MessageInput) => MessageHandle',
            '—',
            '显示对应类型的消息'
          ],
          ['close', '() => void', '—', '关闭返回句柄对应的消息']
        ]
      },
      {
        title: 'MessageOptions',
        rows: [
          ['content', 'string', '必填', '消息文字'],
          ['type', "'success' | 'info' | 'warning' | 'error'", "'info'", '图标语义类型'],
          ['duration', 'number', '3000', '显示时长，单位毫秒，0 表示不自动关闭'],
          ['closable', 'boolean', 'false', '显示关闭按钮']
        ]
      }
    ]
  },
  {
    id: 'button',
    title: '按钮',
    name: 'MButton',
    description: '触发操作，支持不同语义、尺寸和加载状态。',
    exampleLabel: '类型、状态与尺寸',
    code: `<MButton type="primary" :icon="Settings">设置</MButton>\n<MButton size="small" loading>加载中</MButton>\n<MButton circle :icon="Settings" />`,
    api: [
      {
        title: '属性',
        rows: [
          [
            'type',
            "'primary' | 'success' | 'warning' | 'error' | 'info' | 'text'",
            "'primary'",
            '按钮的语义样式'
          ],
          ['size', "'small' | 'medium' | 'large'", "'medium'", '按钮尺寸'],
          ['circle', 'boolean', 'false', '圆形按钮，隐藏默认插槽'],
          ['icon', 'IconNode', '—', '按钮图标'],
          ['disabled', 'boolean', 'false', '禁用按钮'],
          ['loading', 'boolean', 'false', '显示加载图标并禁用按钮']
        ]
      },
      { title: '插槽', rows: [['default', '—', '—', '按钮内容']] }
    ]
  },
  {
    id: 'icon',
    title: '图标',
    name: 'MIcon',
    description: '渲染 Lucide 图标，并可设置尺寸和颜色。',
    exampleLabel: '尺寸与颜色',
    code: `<MIcon :icon="Server" />\n<MIcon :icon="Settings" :size="32" color="currentColor" />`,
    api: [
      {
        title: '属性',
        rows: [
          ['icon', 'IconNode', '必填', 'Lucide 图标数据'],
          ['size', 'number | string', '16', '图标尺寸'],
          ['color', 'string', "'currentColor'", '图标颜色']
        ]
      }
    ]
  },
  {
    id: 'empty',
    title: '空状态',
    name: 'MEmpty',
    description: '在内容为空时展示提示和可选操作。',
    exampleLabel: '默认与紧凑尺寸',
    code: `<MEmpty />\n<MEmpty size="small" title="暂无服务器实例" description="创建实例后，可在这里管理服务器" :icon="Server">\n  <template #actions><MButton @click="openCreateDialog">创建实例</MButton></template>\n</MEmpty>`,
    api: [
      {
        title: '属性',
        rows: [
          ['title', 'string', "'暂无数据'", '主提示文字'],
          ['description', 'string', "''", '补充说明'],
          ['icon', 'IconNode', 'Inbox', '默认图标'],
          ['size', "'small' | 'medium'", "'medium'", '组件尺寸']
        ]
      },
      {
        title: '插槽',
        rows: [
          ['icon', 'slot', '—', '自定义图标，覆盖 icon 属性'],
          ['title', 'slot', '—', '自定义主提示，覆盖 title 属性'],
          ['description', 'slot', '—', '自定义说明，覆盖 description 属性'],
          ['actions', 'slot', '—', '自定义操作内容']
        ]
      }
    ]
  },
  {
    id: 'breadcrumb',
    title: '面包屑',
    name: 'MBreadcrumb',
    description: '展示当前位置的层级路径，最后一项表示当前页面。',
    exampleLabel: '路径与图标',
    code: `const items = [\n  { key: 'home', label: '首页' },\n  { key: 'servers', label: '服务器', icon: Server },\n  { key: 'instances', label: '实例管理' }\n]\n\n<MBreadcrumb :items="items" />`,
    api: [
      { title: '属性', rows: [['items', 'MBreadcrumbItem[]', '必填', '按层级排列的路径项']] },
      {
        title: 'MBreadcrumbItem',
        rows: [
          ['key', 'string', '必填', '路径项唯一标识'],
          ['label', 'string', '必填', '显示文字'],
          ['icon', 'IconNode', '—', '路径项图标']
        ]
      }
    ]
  },
  {
    id: 'dropdown',
    title: '下拉菜单',
    name: 'MDropdown',
    description: '在浮层中展示一组操作，支持受控状态和禁用项。',
    exampleLabel: '点击打开菜单',
    code: `const items = [\n  { key: 'profile', label: '个人资料', icon: UserRound },\n  { key: 'logout', label: '退出登录', danger: true }\n]\n\n<MDropdown :items="items" @select="handleSelect">账户菜单</MDropdown>`,
    api: [
      {
        title: '属性',
        rows: [
          ['items', 'MDropdownItem[]', '必填', '菜单项，空数组显示空状态'],
          ['open', 'boolean', '—', '受控的展开状态，可使用 v-model:open'],
          ['disabled', 'boolean', 'false', '禁用触发器'],
          ['placement', "'top' | 'bottom' | 'left' | 'right'", "'bottom'", '浮层首选方向']
        ]
      },
      {
        title: 'MDropdownItem',
        rows: [
          ['key', 'string', '必填', '菜单项唯一标识'],
          ['label', 'string', '必填', '显示文字'],
          ['icon', 'IconNode', '—', '菜单项图标'],
          ['disabled', 'boolean', '—', '禁用该项'],
          ['danger', 'boolean', '—', '使用危险操作样式']
        ]
      },
      {
        title: '事件与插槽',
        rows: [
          ['select', '(item: MDropdownItem)', '—', '选择可用菜单项时触发'],
          ['update:open', '(open: boolean)', '—', '展开状态变化时触发'],
          ['default', 'slot', '—', '触发器内容']
        ]
      }
    ]
  },
  {
    id: 'tooltip',
    title: '提示',
    name: 'MTooltip',
    description: '为触发内容提供简短的补充说明。',
    exampleLabel: '悬停查看提示',
    code: `<MTooltip content="查看服务器状态" placement="top">\n  <MButton type="text">查看状态</MButton>\n</MTooltip>\n\n<MTooltip><MButton>更多</MButton><template #content>自定义内容</template></MTooltip>`,
    api: [
      {
        title: '属性',
        rows: [
          ['content', 'string', "''", '默认提示内容'],
          ['open', 'boolean', '—', '受控显示状态，可使用 v-model:open'],
          ['disabled', 'boolean', 'false', '禁用提示'],
          ['placement', "'top' | 'bottom' | 'left' | 'right'", "'top'", '浮层首选方向'],
          ['showDelay', 'number', '300', '显示延迟，单位毫秒'],
          ['hideDelay', 'number', '100', '隐藏延迟，单位毫秒']
        ]
      },
      {
        title: '事件与插槽',
        rows: [
          ['update:open', '(open: boolean)', '—', '显示状态变化时触发'],
          ['default', 'slot', '—', '触发提示的内容'],
          ['content', 'slot', '—', '自定义提示内容，覆盖 content 属性']
        ]
      }
    ]
  },
  {
    id: 'navigation',
    title: '侧边导航',
    name: 'MSidebarNav',
    description: '按分组展示路由入口，并支持收起和当前项指示。',
    exampleLabel: '选择菜单或切换收起状态',
    code: `const items = [\n  { to: '/instances', label: '实例管理', icon: Server, group: '服务器' }\n]\n\n<MSidebarNav :items="items" active-to="/instances" @select="handleSelect" />`,
    api: [
      {
        title: '属性',
        rows: [
          ['items', 'MSidebarNavItem[]', '必填', '导航项，按 group 首次出现的顺序分组'],
          ['activeTo', 'string', '—', '当前选中项的路径'],
          ['collapsed', 'boolean', '—', '收起文字并显示悬停提示']
        ]
      },
      {
        title: 'MSidebarNavItem',
        rows: [
          ['to', 'string', '必填', '目标路由路径'],
          ['label', 'string', '必填', '显示文字'],
          ['group', 'string', '必填', '分组名称，空字符串不显示标题'],
          ['icon', 'IconNode', '必填', '导航图标']
        ]
      },
      {
        title: '事件',
        rows: [['select', '(item: MSidebarNavItem, event: MouseEvent)', '—', '点击导航项时触发']]
      }
    ]
  },
  {
    id: 'layout',
    title: '页面布局',
    name: 'MLayout',
    description: '组合页头、侧栏、内容和页脚，组织管理界面的基本结构。',
    exampleLabel: '布局区域',
    code: `<MLayout>\n  <MHeader :height="48">页头</MHeader>\n  <MSidebar :width="240" :collapsed="collapsed" :collapsed-width="64">侧栏</MSidebar>\n  <MContent>页面内容</MContent>\n  <MFooter :height="36">页脚</MFooter>\n</MLayout>`,
    api: [
      {
        title: '组件与属性',
        rows: [
          ['MLayout', 'default slot', '—', '布局容器，支持嵌套布局'],
          ['MHeader.height', 'number | string', '48', '页头高度'],
          ['MSidebar.width', 'number | string', '240', '侧栏宽度'],
          ['MSidebar.collapsed', 'boolean', '—', '是否使用收起宽度'],
          ['MSidebar.collapsedWidth', 'number | string', '—', '收起宽度，未设置时使用 width'],
          ['MContent', 'default slot', '—', '可滚动的内容区域'],
          ['MFooter.height', 'number | string', '36', '页脚高度']
        ]
      },
      {
        title: '插槽',
        rows: [['default', 'slot', '—', '各布局组件均通过默认插槽接收内容；数字尺寸按像素处理']]
      }
    ]
  },
  {
    id: 'provider',
    title: '全局配置',
    name: 'MConfigProvider',
    description: '向子组件提供主题，并作为提示与下拉浮层的挂载容器。',
    exampleLabel: '局部深色主题',
    code: `<MConfigProvider theme="dark">\n  <MButton>保存设置</MButton>\n</MConfigProvider>`,
    api: [
      {
        title: '属性',
        rows: [['theme', "'light' | 'dark'", '继承父级，根节点为 light', '设置子组件主题']]
      },
      { title: '插槽', rows: [['default', 'slot', '—', '需要共享配置的组件内容']] }
    ]
  }
]
