# WebSocket Chat Reliability Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Improve the existing single-instance chat WebSocket so users can communicate in real time and recover missed messages from persisted storage after reconnecting.

**Architecture:** Keep the current `/ws/chat` Spring WebSocket endpoint and `EsChatServiceImpl` persistence path. Add small protocol handling in the WebSocket handler for ping/pong and request validation, then improve the Vue socket wrapper with heartbeat and reconnect callbacks; `Chat.vue` refreshes sessions and the active message list after reconnect so database state remains authoritative.

**Tech Stack:** Spring Boot 3, Spring WebSocket, Fastjson2, Vue 2, Element UI.

---

## File Structure

- Modify `ershou-framework/src/main/java/com/ershou/framework/websocket/ChatWebSocketHandler.java`: validate parsed request, handle ping messages, avoid null request errors, and return consistent payload codes.
- Modify `ershou-ui/src/utils/chatSocket.js`: add heartbeat, automatic reconnect, manual close handling, and reconnect-open callback.
- Modify `ershou-ui/src/views/front/Chat.vue`: refresh persisted sessions/messages when the socket reconnects, and close timers on component destroy.
- Verify with Maven compile for backend and production build for frontend.

## Task 1: Backend WebSocket Protocol Hardening

**Files:**
- Modify: `ershou-framework/src/main/java/com/ershou/framework/websocket/ChatWebSocketHandler.java`

- [ ] **Step 1: Add a failing test or compile-time target**

Current project has no test dependencies or existing `src/test` tree. If adding test dependencies is approved later, create a unit test for malformed JSON, missing `sessionId`, blank content, and `{"type":"ping"}`. For this pass, preserve behavior through production code changes and verify with module compilation.

- [ ] **Step 2: Implement minimal backend handling**

Required behavior:

```java
if payload type is ping:
    send {type:"pong", code:200, msg:"pong", data:null}
else:
    parse EsChatSendRequest
    reject null request, null sessionId, blank content
    call chatService.sendMessage(userId, sessionId, content)
    push persisted message to sender and receiver
```

- [ ] **Step 3: Verify backend compilation**

Run: `mvn -pl ershou-framework -am -DskipTests compile`

Expected: build succeeds without compilation errors.

## Task 2: Frontend Socket Reconnect And Heartbeat

**Files:**
- Modify: `ershou-ui/src/utils/chatSocket.js`

- [ ] **Step 1: Implement reconnect-aware socket wrapper**

Required API remains compatible with current callers:

```javascript
createChatSocket({ onMessage, onOpen, onClose, onError })
```

Add optional callbacks and options:

```javascript
createChatSocket({ onMessage, onOpen, onClose, onError, onReconnectOpen }, { reconnectDelay, heartbeatInterval })
```

Behavior:
- Send `{ type: 'ping' }` periodically while the socket is open.
- Reconnect automatically after abnormal close or error.
- `close()` marks the socket as manually closed and stops timers.
- `send(data)` returns `false` unless the active socket is open.

- [ ] **Step 2: Verify frontend syntax/build**

Run: `npm run build:prod` in `ershou-ui`.

Expected: build succeeds.

## Task 3: Chat Page Persistence Resync After Reconnect

**Files:**
- Modify: `ershou-ui/src/views/front/Chat.vue`

- [ ] **Step 1: Use reconnect callback**

On reconnect open:
- Set `socketConnected = true`.
- Reload session list from REST.
- Reload current active session messages from REST.
- Keep `es_chat_message` data as the source of truth, so messages missed during disconnection appear after reconnect.

- [ ] **Step 2: Avoid duplicate route churn and message duplication**

Required behavior:
- `selectSession` should only replace the route if the requested `sessionId` differs from the current route query.
- When socket receives a message, do not push it if its `messageId` already exists.

- [ ] **Step 3: Verify frontend build**

Run: `npm run build:prod` in `ershou-ui`.

Expected: build succeeds.

## Self-Review

- The plan covers the approved single-instance scope.
- It does not introduce Redis, STOMP, or new infrastructure.
- The persistence source of truth remains the existing database tables and REST history APIs.
- It avoids changing database schema and existing public REST contracts.
