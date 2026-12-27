/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.calendar.internal.exportimport.data.handler.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.calendar.model.Calendar;
import com.liferay.calendar.model.CalendarBooking;
import com.liferay.calendar.model.CalendarResource;
import com.liferay.calendar.service.CalendarBookingLocalService;
import com.liferay.calendar.test.util.CalendarBookingTestUtil;
import com.liferay.calendar.test.util.CalendarTestUtil;
import com.liferay.calendar.test.util.RecurrenceTestUtil;
import com.liferay.exportimport.kernel.lar.StagedModelDataHandlerUtil;
import com.liferay.exportimport.test.util.lar.BaseWorkflowedStagedModelDataHandlerTestCase;
import com.liferay.petra.lang.SafeCloseable;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.StagedModel;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.util.Time;
import com.liferay.portal.kernel.workflow.WorkflowConstants;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Adam Brandizzi
 */
@RunWith(Arquillian.class)
public class CalendarBookingStagedModelDataHandlerTest
	extends BaseWorkflowedStagedModelDataHandlerTestCase {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new LiferayIntegrationTestRule();

	@Test
	public void testImportedCalendarBookingHasRecurringParentCalendarBookingId()
		throws Exception {

		initExport();

		CalendarBooking calendarBooking = _addRecurringCalendarBooking();

		CalendarBooking calendarBookingInstance =
			_updateCalendarBookingInstance(calendarBooking);

		StagedModelDataHandlerUtil.exportStagedModel(
			portletDataContext, calendarBooking);

		StagedModelDataHandlerUtil.exportStagedModel(
			portletDataContext, calendarBookingInstance);

		try (SafeCloseable safeCloseable = initImportWithSafeCloseable()) {
			CalendarBooking importedCalendarBookingInstance =
				_importCalendarBooking(calendarBookingInstance);

			CalendarBooking importedCalendarBooking =
				(CalendarBooking)getStagedModel(
					calendarBooking.getUuid(), liveGroup);

			Assert.assertEquals(
				importedCalendarBooking.getCalendarBookingId(),
				importedCalendarBookingInstance.
					getRecurringCalendarBookingId());
		}

		_testImportedCalendarBookingOfPendingRecurringCalendarBooking();
	}

	@Override
	protected Map<String, List<StagedModel>> addDependentStagedModelsMap(
			Group group)
		throws Exception {

		Map<String, List<StagedModel>> dependentStagedModelsMap =
			new HashMap<>();

		Calendar calendar = CalendarTestUtil.addCalendarResourceCalendar(group);

		addDependentStagedModel(
			dependentStagedModelsMap, CalendarResource.class,
			calendar.getCalendarResource());

		return dependentStagedModelsMap;
	}

	@Override
	protected StagedModel addStagedModel(
			Group group,
			Map<String, List<StagedModel>> dependentStagedModelsMap)
		throws Exception {

		ServiceContext serviceContext =
			ServiceContextTestUtil.getServiceContext(
				group, TestPropsValues.getUserId());

		List<StagedModel> dependentStagedModels = dependentStagedModelsMap.get(
			CalendarResource.class.getSimpleName());

		CalendarResource calendarResource =
			(CalendarResource)dependentStagedModels.get(0);

		return CalendarBookingTestUtil.addRegularCalendarBooking(
			TestPropsValues.getUser(), calendarResource.getDefaultCalendar(),
			serviceContext);
	}

	@Override
	protected StagedModel addStagedModelWithExternalReferenceCode(
			Group group, String externalReferenceCode,
			Map<String, List<StagedModel>> dependentStagedModelsMap)
		throws Exception {

		CalendarBooking calendarBooking = (CalendarBooking)addStagedModel(
			group, dependentStagedModelsMap);

		calendarBooking.setExternalReferenceCode(externalReferenceCode);

		return _calendarBookingLocalService.updateCalendarBooking(
			calendarBooking);
	}

	@Override
	protected List<StagedModel> addWorkflowedStagedModels(Group group)
		throws Exception {

		List<StagedModel> stagedModels = new ArrayList<>();

		ServiceContext serviceContext =
			ServiceContextTestUtil.getServiceContext(
				group, TestPropsValues.getUserId());

		Calendar calendar = CalendarTestUtil.addCalendar(group, serviceContext);

		CalendarBooking approvedCalendarBooking =
			CalendarBookingTestUtil.addRegularCalendarBooking(
				TestPropsValues.getUser(), calendar, serviceContext);

		stagedModels.add(approvedCalendarBooking);

		serviceContext = ServiceContextTestUtil.getServiceContext(
			group, TestPropsValues.getUserId());

		calendar = CalendarTestUtil.addCalendar(group, serviceContext);

		CalendarBooking pendingCalendarBooking =
			CalendarBookingTestUtil.addRegularCalendarBookingWithWorkflow(
				TestPropsValues.getUser(), calendar, serviceContext);

		stagedModels.add(pendingCalendarBooking);

		return stagedModels;
	}

	@Override
	protected StagedModel getStagedModel(String uuid, Group group)
		throws PortalException {

		return _calendarBookingLocalService.getCalendarBookingByUuidAndGroupId(
			uuid, group.getGroupId());
	}

	@Override
	protected Class<? extends StagedModel> getStagedModelClass() {
		return CalendarBooking.class;
	}

	@Override
	protected boolean isCommentableStagedModel() {
		return true;
	}

	private CalendarBooking _addRecurringCalendarBooking() throws Exception {
		ServiceContext serviceContext =
			ServiceContextTestUtil.getServiceContext(
				stagingGroup, TestPropsValues.getUserId());

		return CalendarBookingTestUtil.addRecurringCalendarBooking(
			TestPropsValues.getUser(),
			CalendarTestUtil.addCalendar(stagingGroup, serviceContext),
			RecurrenceTestUtil.getDailyRecurrence(), serviceContext);
	}

	private CalendarBooking _importCalendarBooking(
			CalendarBooking calendarBooking)
		throws Exception {

		StagedModelDataHandlerUtil.importStagedModel(
			portletDataContext, readExportedStagedModel(calendarBooking));

		return (CalendarBooking)getStagedModel(
			calendarBooking.getUuid(), liveGroup);
	}

	private void _testImportedCalendarBookingOfPendingRecurringCalendarBooking()
		throws Exception {

		initExport();

		CalendarBooking calendarBooking = _addRecurringCalendarBooking();

		CalendarBooking calendarBookingInstance =
			_updateCalendarBookingInstance(calendarBooking);

		Assert.assertEquals(
			calendarBooking.getCalendarBookingId(),
			calendarBookingInstance.getRecurringCalendarBookingId());

		_calendarBookingLocalService.updateStatus(
			TestPropsValues.getUserId(), calendarBooking.getCalendarBookingId(),
			WorkflowConstants.STATUS_PENDING,
			ServiceContextTestUtil.getServiceContext(
				stagingGroup, TestPropsValues.getUserId()));

		StagedModelDataHandlerUtil.exportStagedModel(
			portletDataContext, calendarBookingInstance);

		try (SafeCloseable safeCloseable = initImportWithSafeCloseable()) {
			CalendarBooking importedCalendarBookingInstance =
				_importCalendarBooking(calendarBookingInstance);

			Assert.assertTrue(
				importedCalendarBookingInstance.isMasterRecurringBooking());
		}
	}

	private CalendarBooking _updateCalendarBookingInstance(
			CalendarBooking calendarBooking)
		throws Exception {

		return _calendarBookingLocalService.updateCalendarBookingInstance(
			TestPropsValues.getUserId(), calendarBooking.getCalendarBookingId(),
			2, calendarBooking.getCalendarId(), calendarBooking.getTitleMap(),
			calendarBooking.getDescriptionMap(), calendarBooking.getLocation(),
			calendarBooking.getStartTime() + (Time.DAY * 2),
			calendarBooking.getEndTime() + (Time.DAY * 2),
			calendarBooking.isAllDay(), null, false, 0, null, 0, null,
			ServiceContextTestUtil.getServiceContext(
				stagingGroup, TestPropsValues.getUserId()));
	}

	@Inject
	private CalendarBookingLocalService _calendarBookingLocalService;

}