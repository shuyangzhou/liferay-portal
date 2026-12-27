/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.dispatch.rest.resource.v1_0.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.dispatch.executor.DispatchTaskClusterMode;
import com.liferay.dispatch.executor.DispatchTaskExecutorRegistry;
import com.liferay.dispatch.rest.client.dto.v1_0.DispatchTrigger;
import com.liferay.dispatch.service.DispatchTriggerLocalService;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.SetUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.test.log.LogCapture;
import com.liferay.portal.test.log.LogEntry;
import com.liferay.portal.test.log.LoggerTestUtil;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.vulcan.util.LocalizedMapUtil;

import jakarta.ws.rs.BadRequestException;

import java.util.List;

import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Nilton Vieira
 */
@RunWith(Arquillian.class)
public class DispatchTriggerResourceTest
	extends BaseDispatchTriggerResourceTestCase {

	@Ignore
	@Override
	@Test
	public void testGraphQLGetDispatchTriggersPage() throws Exception {
		super.testGraphQLGetDispatchTriggersPage();
	}

	@Ignore
	@Override
	@Test
	public void testGraphQLPostDispatchTrigger() throws Exception {
		super.testGraphQLPostDispatchTrigger();
	}

	@Override
	@Test
	public void testPostDispatchTrigger() throws Exception {
		_addDispatchTrigger(randomDispatchTrigger());

		_testPostDispatchTriggerWithDuplicateName();
		_testPostDispatchTriggerWithInvalidDispatchTaskExecutorType();
		_testPostDispatchTriggerWithInvalidName();
		_testPostDispatchTriggerWithInvalidTimeZoneId();
		_testPostDispatchTriggerWithSchedule();
	}

	@Override
	@Test
	public void testPostDispatchTriggerRun() throws Exception {
		DispatchTrigger dispatchTrigger = _addDispatchTrigger(
			randomDispatchTrigger());

		dispatchTriggerResource.postDispatchTriggerRun(dispatchTrigger.getId());
	}

	@Override
	protected String[] getAdditionalAssertFieldNames() {
		return new String[] {"dispatchTaskExecutorType", "name"};
	}

	@Override
	protected DispatchTrigger randomDispatchTrigger() throws Exception {
		return new DispatchTrigger() {
			{
				active = false;
				companyId = RandomTestUtil.randomLong();
				cronExpression = "0 0 0 1 1 ?";
				dispatchTaskClusterMode =
					DispatchTaskClusterMode.NOT_APPLICABLE.getMode();
				dispatchTaskExecutorType = SetUtil.randomElement(
					_dispatchTaskExecutorRegistry.
						getDispatchTaskExecutorTypes());
				dispatchTaskSettings = LocalizedMapUtil.getI18nMap(
					RandomTestUtil.randomLocaleStringMap());
				endDate = RandomTestUtil.nextDate();
				externalReferenceCode = StringUtil.toLowerCase(
					RandomTestUtil.randomString());
				id = RandomTestUtil.randomLong();
				name = StringUtil.toLowerCase(RandomTestUtil.randomString());
				overlapAllowed = RandomTestUtil.randomBoolean();
				startDate = RandomTestUtil.nextDate();
				system = RandomTestUtil.randomBoolean();
				timeZoneId = "UTC";
				userId = RandomTestUtil.randomLong();
			}
		};
	}

	@Override
	protected DispatchTrigger testGetDispatchTriggersPage_addDispatchTrigger(
			DispatchTrigger dispatchTrigger)
		throws Exception {

		return _addDispatchTrigger(dispatchTrigger);
	}

	private DispatchTrigger _addDispatchTrigger(DispatchTrigger dispatchTrigger)
		throws Exception {

		return dispatchTriggerResource.postDispatchTrigger(dispatchTrigger);
	}

	private void _testPostDispatchTriggerWithDuplicateName() throws Exception {
		DispatchTrigger postDispatchTrigger = _addDispatchTrigger(
			randomDispatchTrigger());

		DispatchTrigger randomDispatchTrigger = randomDispatchTrigger();

		randomDispatchTrigger.setName(postDispatchTrigger.getName());

		assertHttpResponseStatusCode(
			409,
			dispatchTriggerResource.postDispatchTriggerHttpResponse(
				randomDispatchTrigger));
	}

	private void _testPostDispatchTriggerWithInvalidDispatchTaskExecutorType()
		throws Exception {

		DispatchTrigger randomDispatchTrigger = randomDispatchTrigger();

		randomDispatchTrigger.setDispatchTaskExecutorType(
			RandomTestUtil.randomString());

		assertHttpResponseStatusCode(
			400,
			dispatchTriggerResource.postDispatchTriggerHttpResponse(
				randomDispatchTrigger));
	}

	private void _testPostDispatchTriggerWithInvalidName() throws Exception {
		DispatchTrigger randomDispatchTrigger = randomDispatchTrigger();

		randomDispatchTrigger.setName("");

		assertHttpResponseStatusCode(
			400,
			dispatchTriggerResource.postDispatchTriggerHttpResponse(
				randomDispatchTrigger));
	}

	private void _testPostDispatchTriggerWithInvalidTimeZoneId()
		throws Exception {

		DispatchTrigger randomDispatchTrigger = randomDispatchTrigger();
		String timeZoneId = RandomTestUtil.randomString();

		randomDispatchTrigger.setTimeZoneId(timeZoneId);

		try (LogCapture logCapture = LoggerTestUtil.configureLog4JLogger(
				"com.liferay.portal.vulcan.internal.jaxrs.exception.mapper." +
					"WebApplicationExceptionMapper",
				LoggerTestUtil.ERROR)) {

			assertHttpResponseStatusCode(
				400,
				dispatchTriggerResource.postDispatchTriggerHttpResponse(
					randomDispatchTrigger));

			List<LogEntry> logEntries = logCapture.getLogEntries();

			LogEntry logEntry = logEntries.get(0);

			Assert.assertEquals(
				"No time zone exists with ID \"" + timeZoneId + "\"",
				logEntry.getMessage());
			Assert.assertEquals(LoggerTestUtil.ERROR, logEntry.getPriority());

			Throwable throwable = logEntry.getThrowable();

			Assert.assertSame(BadRequestException.class, throwable.getClass());

			Assert.assertEquals(logEntries.toString(), 1, logEntries.size());
		}
	}

	private void _testPostDispatchTriggerWithSchedule() throws Exception {
		DispatchTrigger randomDispatchTrigger = randomDispatchTrigger();

		randomDispatchTrigger.setActive(true);
		randomDispatchTrigger.setOverlapAllowed(true);
		randomDispatchTrigger.setTimeZoneId("America/Los_Angeles");

		DispatchTrigger postDispatchTrigger = _addDispatchTrigger(
			randomDispatchTrigger);

		try {
			Assert.assertTrue(postDispatchTrigger.getActive());
			Assert.assertEquals(
				randomDispatchTrigger.getCronExpression(),
				postDispatchTrigger.getCronExpression());
			Assert.assertTrue(postDispatchTrigger.getOverlapAllowed());
			Assert.assertEquals(
				randomDispatchTrigger.getTimeZoneId(),
				postDispatchTrigger.getTimeZoneId());
			Assert.assertNotNull(
				_dispatchTriggerLocalService.getNextFireDate(
					postDispatchTrigger.getId()));
		}
		finally {
			_dispatchTriggerLocalService.deleteDispatchTrigger(
				postDispatchTrigger.getId());
		}
	}

	@Inject
	private DispatchTaskExecutorRegistry _dispatchTaskExecutorRegistry;

	@Inject
	private DispatchTriggerLocalService _dispatchTriggerLocalService;

}