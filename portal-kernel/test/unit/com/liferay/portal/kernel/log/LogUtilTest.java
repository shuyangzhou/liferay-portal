/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.kernel.log;

import com.liferay.portal.kernel.test.util.RandomTestUtil;

import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.Assert;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class LogUtilTest {

	@Test
	public void testLog() {
		StackTraceElement[] stackTraceElements =
			new StackTraceElement[LogUtil.STACK_TRACE_LENGTH + 1];

		Arrays.fill(
			stackTraceElements,
			new StackTraceElement(
				RandomTestUtil.randomString(), RandomTestUtil.randomString(),
				RandomTestUtil.randomString(), RandomTestUtil.randomInt()));

		Exception exception = new Exception();

		exception.setStackTrace(stackTraceElements);

		AtomicReference<StackTraceElement[]> atomicReference =
			new AtomicReference<>();

		LogUtil.log(
			new LogWrapper(null) {

				@Override
				public void error(Throwable throwable) {
					atomicReference.set(throwable.getStackTrace());
				}

			},
			exception);

		Assert.assertArrayEquals(
			Arrays.copyOf(stackTraceElements, LogUtil.STACK_TRACE_LENGTH),
			atomicReference.get());

		Assert.assertArrayEquals(stackTraceElements, exception.getStackTrace());
	}

}