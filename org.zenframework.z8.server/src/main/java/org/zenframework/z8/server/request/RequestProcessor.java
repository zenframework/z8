package org.zenframework.z8.server.request;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.zenframework.z8.server.config.ServerConfig;
import org.zenframework.z8.server.engine.ApplicationServer;
import org.zenframework.z8.server.exceptions.AccessDeniedException;
import org.zenframework.z8.server.json.Json;
import org.zenframework.z8.server.json.parser.JsonObject;
import org.zenframework.z8.server.logs.Trace;
import org.zenframework.z8.server.types.guid;

public class RequestProcessor {
	class RequestInfo {
		Thread thread;
		IRequest request;
		IResponse response;
	}

	private static Map<String, RequestInfo> requests = Collections.synchronizedMap(new HashMap<String, RequestInfo>());

	private boolean isThreadAlive(Thread thread) {
		try {
			return thread.isAlive();
		} catch(Throwable e) {
			Trace.logError(e);
			return false;
		}
	}

	private void writeCancelled(String id, IResponse response) {
		JsonObject writer = new JsonObject();
		writer.put(Json.request, id);
		writer.put(Json.success, false);
		writer.put(Json.cancelled, true);
		writer.put(Json.info, new JsonObject());
		response.setContent(writer.toString());
	}

	public void processRequest(IRequest request, IResponse response) {
		String id = request.getParameter(Json.retry);
		boolean cancel = Boolean.parseBoolean(request.getParameter(Json.cancel));
		RequestInfo info;

		if(id == null) {
			if(cancel)
				throw new IllegalArgumentException("Cancel requires retry");

			RequestDispatcher dispatcher = new RequestDispatcher(request, response);

			final RequestInfo newInfo = new RequestInfo();
			newInfo.request = request;
			newInfo.response = response;
			final String requestId = id = guid.create().toString();
			newInfo.thread = new Thread(() -> {
				try {
					dispatcher.run();
				} finally {
					if(newInfo.request.isCancelled())
						requests.remove(requestId, newInfo);
				}
			}, "Client-" + request.getParameter(Json.ip));

			info = newInfo;
			requests.put(id, info);

			info.thread.start();
		} else {
			info = requests.get(id);
			if(info == null) {
				if(cancel) {
					writeCancelled(id, response);
					return;
				}

				throw new RuntimeException("Bad retry request");
			}

			if(!info.request.getSession().id().equals(request.getSession().id()))
				throw new AccessDeniedException();
		}

		if(cancel)
			info.request.cancel();

		int timeout = ServerConfig.applicationServerRequestTimeout();
		long deadline = System.nanoTime() + timeout * 1000000000L;
		while(isThreadAlive(info.thread)) {
			long remaining = timeout == 0 ? Long.MAX_VALUE : deadline - System.nanoTime();
			if(remaining <= 0)
				break;

			try {
				long wait = timeout == 0 ? 0 : Math.max(1, remaining / 1000000);
				if(info.request.isCancelled())
					wait = wait == 0 ? 100 : Math.min(wait, 100);

				info.thread.join(wait);
			} catch(InterruptedException e) {
				Thread.currentThread().interrupt();
				break;
			}

			if(info.request.isCancelled() && isThreadAlive(info.thread))
				info.request.cancel();
		}

		if(isThreadAlive(info.thread)) {
			JsonObject writer = new JsonObject();
			writer.put(Json.request, id);
			writer.put(Json.success, true);
			writer.put(Json.type, "event");
			writer.put(Json.retry, id);
			writer.put(Json.server, ApplicationServer.id);
			writer.put(Json.session, request.getSession().id());
			response.setContent(writer.toString());
		} else {
			requests.remove(id, info);

			if(info.request.isCancelled()) {
				writeCancelled(id, response);
			} else if(response != info.response) {
				response.setInputStream(info.response.getInputStream());
				response.setContentType(info.response.getContentType());
			}
		}
	}
}
