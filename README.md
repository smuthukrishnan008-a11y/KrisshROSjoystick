# KrisshROSjoystick

An Android joystick app that drives the ROS 2 turtlesim robot through rosbridge.

![Joystick app and ROS 2 turtle demo](demo.gif)

## How it works
Phone app → USB (adb reverse) → rosbridge → `/turtle1/cmd_vel` → turtlesim

## Built with
- Kotlin and Jetpack Compose
- OkHttp WebSocket
- ROS 2 Humble on WSL (Ubuntu 22.04)

## Run it
1. Start the turtle: `ros2 run turtlesim turtlesim_node`
2. Start the bridge: `ros2 launch rosbridge_server rosbridge_websocket_launch.xml`
3. Link the phone: `adb reverse tcp:9090 tcp:9090`
4. Open the app, tap **Connect** and drag the joystick.

