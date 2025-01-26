import _ from '@wolfx/lodash';
import { LogConstants } from '../common/LogConstants';
import { WebsocketMessage, WebsocketService } from '../service/WebsocketService';
import { logInfo } from '../utils/LogUtils';
import { WindowUtils } from '../utils/WindowUtils';

@Observed
export class TaskItem {
  taskName: string = ''
  uuid: string = ''
  progress: number = 0.0
  progressDetail: string = ''
  taskGroupName: string = '';
}

@Observed
export class TaskGroupVO {
  taskGroupName: string = '';
  taskList: Array<TaskItem> = []
}

/**
 */
@Observed
export class TaskViewModel {
  taskGroupList: Array<TaskGroupVO> = []
  taskAmount: number = 0
  currTaskName: string = ""
  showPopup: boolean = false;
  currTaskProgress: number = 0.0
  /**
   * websocket task消息
   * @param data
   */
  onTaskReceiveEvent?: (data: WebsocketMessage) => void;

  computeSum() {
    let sum = 0;
    for (let taskGroup of this.taskGroupList) {
      if (taskGroup.taskList) {
        sum = sum + taskGroup.taskList.length
      }

    }
    this.taskAmount = sum;
    console.info("task taskAmount", this.taskAmount)

  }


  init() {
    this.onTaskReceiveEvent = (data: WebsocketMessage) => {

      logInfo(LogConstants.websocket, `message:${JSON.stringify(data)}`)
      //再次赋值触发绑定
      logInfo(LogConstants.websocket, `task message ${JSON.stringify(data)}`)
      switch (data.subEvent) {
      //消息子项
        case "init":
          console.info("task init", JSON.stringify(data))
          this.taskGroupList.splice(0, 999999)
          for (let taskGroup of (data.payload as Array<TaskGroupVO>)) {

            let taskGroupVO = new TaskGroupVO();

            taskGroupVO.taskGroupName = taskGroup.taskGroupName
            taskGroupVO.taskList = taskGroup.taskList.map(v => {
              return _.assign(new TaskItem(), v)
            })
            this.taskGroupList.push(taskGroupVO)

          }
          this.computeSum()
          break;
        case "start":
          console.info("task start", data)

          this.taskStart(data)
          break;
        case "progress":
          this.taskProgress(data)
          break;
        case "error":
          console.info("task error", data)
          this.taskError(data)
          break;
        case "finish":
          console.info("task finish", data)
          this.taskFinish(data)
          break;
      }
    }

    WebsocketService.off(WindowUtils.context, "task", this.onTaskReceiveEvent!)
    WebsocketService.on(WindowUtils.context, "task", this.onTaskReceiveEvent!)


  }

  taskProgress(data: WebsocketMessage) {
    let newTaskItem = data.payload as TaskItem
    let index = this.taskGroupList.findIndex(v => v.taskGroupName === newTaskItem.taskGroupName)
    if (index < 0) {
      return;
    }
    for (let taskItem of this.taskGroupList[index].taskList) {
      if (taskItem.uuid === newTaskItem.uuid) {
        taskItem.progress = newTaskItem.progress
        taskItem.progressDetail = newTaskItem.progressDetail
        break;
      }
    }
  }

  taskStart(data: WebsocketMessage) {
    let taskItem = _.assign(new TaskItem(), data.payload)

    let index = this.taskGroupList.findIndex(v => v.taskGroupName === taskItem.taskGroupName)
    if (index < 0) {
      let taskList: Array<TaskItem> = []
      taskList.push(taskItem)
      this.taskGroupList.push({
        taskGroupName: taskItem.taskGroupName, taskList
      })
    } else {
      this.taskGroupList[index].taskList.push(taskItem)
    }
    this.computeSum()
  }

  taskError(data: WebsocketMessage) {
    let taskItem = _.assign(new TaskItem(), data.payload)
    let index = this.taskGroupList.findIndex(v => v.taskGroupName === taskItem.taskGroupName)
    if (index < 0) {
      return;
    }
    let itemIndex = this.taskGroupList[index].taskList.findIndex(v => v.uuid === taskItem.uuid)
    if (itemIndex < 0) {
      return;
    }
    this.taskGroupList[index].taskList.splice(itemIndex, 1)
    this.computeSum()
  }

  taskFinish(data: WebsocketMessage) {
    let taskItem = _.assign(new TaskItem(), data.payload)
    let index = this.taskGroupList.findIndex(v => v.taskGroupName === taskItem.taskGroupName)
    if (index < 0) {
      return;
    }
    let itemIndex = this.taskGroupList[index].taskList.findIndex(v => v.uuid === taskItem.uuid)
    if (itemIndex < 0) {
      return;
    }
    this.taskGroupList[index].taskList.splice(itemIndex, 1)
    this.computeSum()
  }

  destroy() {
    WebsocketService.off(WindowUtils.context, "task", this.onTaskReceiveEvent!)
  }
}