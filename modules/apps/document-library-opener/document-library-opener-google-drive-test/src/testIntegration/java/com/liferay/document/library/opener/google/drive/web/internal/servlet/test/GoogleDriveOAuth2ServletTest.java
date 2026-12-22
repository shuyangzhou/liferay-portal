/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.document.library.opener.google.drive.web.internal.servlet.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.document.library.opener.oauth.OAuth2State;
import com.liferay.portal.kernel.service.ServiceContextThreadLocal;
import com.liferay.portal.kernel.test.TestInfo;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.portal.test.log.LogCapture;
import com.liferay.portal.test.log.LogEntry;
import com.liferay.portal.test.log.LoggerTestUtil;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;

import jakarta.servlet.Servlet;
import jakarta.servlet.http.HttpSession;

import java.util.List;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

/**
 * @author Brian Wulbern
 */
@RunWith(Arquillian.class)
public class GoogleDriveOAuth2ServletTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new LiferayIntegrationTestRule();

	@Before
	public void setUp() throws Exception {
		ServiceContextThreadLocal.pushServiceContext(
			ServiceContextTestUtil.getServiceContext());
	}

	@After
	public void tearDown() {
		ServiceContextThreadLocal.popServiceContext();
	}

	@Test
	@TestInfo("LPD-119576")
	public void testDoGet() throws Exception {
		_testDoGetWithInvalidState();
		_testDoGetWithoutCode();
	}

	private void _assertRedirectToPortalURL(
			String failureURL, MockHttpServletRequest mockHttpServletRequest)
		throws Exception {

		MockHttpServletResponse mockHttpServletResponse =
			new MockHttpServletResponse();

		try (LogCapture logCapture = LoggerTestUtil.configureLog4JLogger(
				"com.liferay.portal.util.PortalImpl", LoggerTestUtil.WARN)) {

			_servlet.service(mockHttpServletRequest, mockHttpServletResponse);

			List<LogEntry> logEntries = logCapture.getLogEntries();

			LogEntry logEntry = logEntries.get(0);

			Assert.assertEquals(
				"Redirect URL " + failureURL + " is not allowed",
				logEntry.getMessage());
			Assert.assertEquals(LoggerTestUtil.WARN, logEntry.getPriority());
			Assert.assertNull(logEntry.getThrowable());

			Assert.assertEquals(logEntries.toString(), 1, logEntries.size());
		}

		Assert.assertEquals(
			_portal.getPortalURL(mockHttpServletRequest),
			mockHttpServletResponse.getRedirectedUrl());
	}

	private void _testDoGetWithInvalidState() throws Exception {
		MockHttpServletRequest mockHttpServletRequest =
			new MockHttpServletRequest();

		HttpSession httpSession = mockHttpServletRequest.getSession();

		String failureURL = "http://" + RandomTestUtil.randomString() + ".com";

		httpSession.setAttribute(
			"google-oauth2-state",
			new OAuth2State(
				RandomTestUtil.randomLong(),
				"http://" + RandomTestUtil.randomString() + ".com", failureURL,
				RandomTestUtil.randomString()));

		mockHttpServletRequest.setMethod("GET");
		mockHttpServletRequest.setParameter(
			"state", RandomTestUtil.randomString());

		_assertRedirectToPortalURL(failureURL, mockHttpServletRequest);
	}

	private void _testDoGetWithoutCode() throws Exception {
		MockHttpServletRequest mockHttpServletRequest =
			new MockHttpServletRequest();

		HttpSession httpSession = mockHttpServletRequest.getSession();

		mockHttpServletRequest.setMethod("GET");

		String state = RandomTestUtil.randomString();

		mockHttpServletRequest.setParameter("state", state);

		String failureURL = "http://" + RandomTestUtil.randomString() + ".com";

		httpSession.setAttribute(
			"google-oauth2-state",
			new OAuth2State(
				RandomTestUtil.randomLong(),
				"http://" + RandomTestUtil.randomString() + ".com", failureURL,
				state));

		_assertRedirectToPortalURL(failureURL, mockHttpServletRequest);
	}

	@Inject
	private Portal _portal;

	@Inject(
		filter = "osgi.http.whiteboard.servlet.name=com.liferay.document.library.opener.google.drive.web.internal.servlet.GoogleDriveOAuth2Servlet"
	)
	private Servlet _servlet;

}