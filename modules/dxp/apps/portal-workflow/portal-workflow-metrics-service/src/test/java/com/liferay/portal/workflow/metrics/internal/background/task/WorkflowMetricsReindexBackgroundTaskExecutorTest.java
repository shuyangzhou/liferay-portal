/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.workflow.metrics.internal.background.task;

import com.liferay.petra.concurrent.DefaultNoticeableFuture;
import com.liferay.petra.concurrent.NoticeableFuture;
import com.liferay.petra.function.UnsafeRunnable;
import com.liferay.petra.lang.SafeCloseable;
import com.liferay.portal.kernel.backgroundtask.BackgroundTask;
import com.liferay.portal.kernel.backgroundtask.BackgroundTaskStatusMessageSender;
import com.liferay.portal.kernel.backgroundtask.BackgroundTaskThreadLocal;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.HashMapBuilder;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;
import com.liferay.portal.workflow.metrics.internal.petra.executor.WorkflowMetricsPortalExecutor;
import com.liferay.portal.workflow.metrics.search.background.task.WorkflowMetricsReindexStatusMessageSender;
import com.liferay.portal.workflow.metrics.search.index.reindexer.WorkflowMetricsReindexer;
import com.liferay.portal.workflow.metrics.search.index.reindexer.WorkflowMetricsReindexerRegistry;

import java.io.Serializable;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class WorkflowMetricsReindexBackgroundTaskExecutorTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testExecute() throws Exception {
		WorkflowMetricsReindexBackgroundTaskExecutor
			workflowMetricsReindexBackgroundTaskExecutor =
				new WorkflowMetricsReindexBackgroundTaskExecutor();

		ReflectionTestUtil.setFieldValue(
			workflowMetricsReindexBackgroundTaskExecutor,
			"_backgroundTaskStatusMessageSender",
			ProxyUtil.newProxyInstance(
				WorkflowMetricsReindexBackgroundTaskExecutorTest.class.
					getClassLoader(),
				new Class<?>[] {BackgroundTaskStatusMessageSender.class},
				(proxy, method, args) -> null));
		ReflectionTestUtil.setFieldValue(
			workflowMetricsReindexBackgroundTaskExecutor,
			"_workflowMetricsPortalExecutor",
			new WorkflowMetricsPortalExecutor() {

				@Override
				public <T extends Throwable> NoticeableFuture<?> execute(
					UnsafeRunnable<T> unsafeRunnable) {

					DefaultNoticeableFuture<Object> defaultNoticeableFuture =
						new DefaultNoticeableFuture<>(
							() -> {
								try {
									unsafeRunnable.run();
								}
								catch (Throwable throwable) {
									throw new Exception(throwable);
								}

								return null;
							});

					Thread thread = new Thread(defaultNoticeableFuture);

					thread.start();

					return defaultNoticeableFuture;
				}

			});

		List<Long> backgroundTaskIds = new CopyOnWriteArrayList<>();

		ReflectionTestUtil.setFieldValue(
			workflowMetricsReindexBackgroundTaskExecutor,
			"_workflowMetricsReindexStatusMessageSender",
			ProxyUtil.newProxyInstance(
				WorkflowMetricsReindexBackgroundTaskExecutorTest.class.
					getClassLoader(),
				new Class<?>[] {
					WorkflowMetricsReindexStatusMessageSender.class
				},
				(proxy, method, args) -> {
					backgroundTaskIds.add(
						BackgroundTaskThreadLocal.getBackgroundTaskId());

					return null;
				}));

		WorkflowMetricsReindexer workflowMetricsReindexer =
			(WorkflowMetricsReindexer)ProxyUtil.newProxyInstance(
				WorkflowMetricsReindexBackgroundTaskExecutorTest.class.
					getClassLoader(),
				new Class<?>[] {WorkflowMetricsReindexer.class},
				(proxy, method, args) -> null);

		ReflectionTestUtil.setFieldValue(
			workflowMetricsReindexBackgroundTaskExecutor,
			"_workflowMetricsReindexerRegistry",
			ProxyUtil.newProxyInstance(
				WorkflowMetricsReindexBackgroundTaskExecutorTest.class.
					getClassLoader(),
				new Class<?>[] {WorkflowMetricsReindexerRegistry.class},
				(proxy, method, args) -> {
					String methodName = method.getName();

					if (methodName.equals("containsKey")) {
						return true;
					}

					return workflowMetricsReindexer;
				}));

		Map<String, Serializable> taskContextMap =
			HashMapBuilder.<String, Serializable>put(
				"workflow.metrics.index.entity.names",
				new String[] {
					RandomTestUtil.randomString(), RandomTestUtil.randomString()
				}
			).build();

		BackgroundTask backgroundTask =
			(BackgroundTask)ProxyUtil.newProxyInstance(
				WorkflowMetricsReindexBackgroundTaskExecutorTest.class.
					getClassLoader(),
				new Class<?>[] {BackgroundTask.class},
				(proxy, method, args) -> {
					String methodName = method.getName();

					if (methodName.equals("getCompanyId")) {
						return RandomTestUtil.randomLong();
					}

					return taskContextMap;
				});

		try (SafeCloseable safeCloseable =
				BackgroundTaskThreadLocal.setBackgroundTaskIdWithSafeCloseable(
					_BACKGROUND_TASK_ID)) {

			workflowMetricsReindexBackgroundTaskExecutor.execute(
				backgroundTask);
		}

		Assert.assertEquals(
			Arrays.asList(
				_BACKGROUND_TASK_ID, _BACKGROUND_TASK_ID, _BACKGROUND_TASK_ID),
			backgroundTaskIds);
	}

	private static final long _BACKGROUND_TASK_ID = RandomTestUtil.randomLong();

}