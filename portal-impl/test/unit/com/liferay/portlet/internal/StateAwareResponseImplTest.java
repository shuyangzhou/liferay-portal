/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portlet.internal;

import com.liferay.portal.kernel.model.Layout;
import com.liferay.portal.kernel.model.Portlet;
import com.liferay.portal.kernel.portlet.LiferayStateAwareResponse;
import com.liferay.portal.kernel.portlet.PortletQNameUtil;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.HashMapBuilder;
import com.liferay.portal.kernel.xml.QName;
import com.liferay.portal.kernel.xml.SAXReaderUtil;
import com.liferay.portal.model.impl.LayoutImpl;
import com.liferay.portal.model.impl.PortletAppImpl;
import com.liferay.portal.model.impl.PortletImpl;
import com.liferay.portal.model.impl.PublicRenderParameterImpl;
import com.liferay.portal.test.rule.LiferayUnitTestRule;
import com.liferay.portal.xml.SAXReaderImpl;
import com.liferay.portlet.PublicRenderParametersPool;
import com.liferay.portlet.RenderParametersPool;

import jakarta.portlet.MutableRenderParameters;
import jakarta.portlet.RenderParameters;

import jakarta.servlet.http.HttpServletRequest;

import java.util.Collections;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

/**
 * @author Shuyang Zhou
 */
public class StateAwareResponseImplTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Before
	public void setUp() {
		PortletQNameUtil portletQNameUtil = new PortletQNameUtil();

		portletQNameUtil.setPortletQName(new PortletQNameImpl());

		SAXReaderUtil saxReaderUtil = new SAXReaderUtil();

		saxReaderUtil.setSAXReader(new SAXReaderImpl());

		_layout.setPlid(RandomTestUtil.randomLong());

		PortletAppImpl portletAppImpl = new PortletAppImpl(
			RandomTestUtil.randomString());

		portletAppImpl.setSpecMajorVersion(3);

		_portlet.setPortletApp(portletAppImpl);

		QName qName = SAXReaderUtil.createQName(_NAME_PUBLIC);

		_portlet.addPublicRenderParameter(
			new PublicRenderParameterImpl(_NAME_PUBLIC, qName, portletAppImpl));

		_publicRenderParameterName =
			PortletQNameUtil.getPublicRenderParameterName(qName);
	}

	@Test
	public void testActionResponse() throws Exception {
		_testStateAwareResponse(ActionResponseImpl::new);
	}

	@Test
	public void testEventResponse() throws Exception {
		_testStateAwareResponse(EventResponseImpl::new);
	}

	private void _assertRenderParameters(
			Consumer<StateAwareResponseImpl> consumer,
			String expectedPrivateValue, String expectedPublicValue,
			StateAwareResponseImpl stateAwareResponseImpl)
		throws Exception {

		HttpServletRequest httpServletRequest = new MockHttpServletRequest();

		RenderParametersPool.put(
			httpServletRequest, _layout.getPlid(), _portlet.getPortletId(),
			HashMapBuilder.put(
				_NAME_PRIVATE, new String[] {"old"}
			).build());

		Map<String, String[]> publicRenderParameters =
			PublicRenderParametersPool.get(
				httpServletRequest, _layout.getPlid());

		publicRenderParameters.put(
			_publicRenderParameterName, new String[] {"old"});

		stateAwareResponseImpl.init(
			new TestActionRequestImpl(httpServletRequest),
			new MockHttpServletResponse(), null, _layout, false);

		consumer.accept(stateAwareResponseImpl);

		if (stateAwareResponseImpl.isCalledSetRenderParameter()) {
			ReflectionTestUtil.invoke(
				new PortletContainerImpl(), "_setAllRenderParameters",
				new Class<?>[] {
					HttpServletRequest.class, LiferayStateAwareResponse.class,
					Portlet.class, Layout.class
				},
				httpServletRequest, stateAwareResponseImpl, _portlet, _layout);
		}

		_assertValue(
			expectedPrivateValue, _NAME_PRIVATE,
			RenderParametersPool.get(
				httpServletRequest, _layout.getPlid(),
				_portlet.getPortletId()));
		_assertValue(
			expectedPublicValue, _publicRenderParameterName,
			publicRenderParameters);
	}

	private void _assertValue(
		String expectedValue, String name, Map<String, String[]> parameterMap) {

		String[] values = null;

		if (parameterMap != null) {
			values = parameterMap.get(name);
		}

		if (expectedValue == null) {
			Assert.assertNull(values);
		}
		else {
			Assert.assertArrayEquals(new String[] {expectedValue}, values);
		}
	}

	private void _testStateAwareResponse(
			Supplier<StateAwareResponseImpl> supplier)
		throws Exception {

		_assertRenderParameters(
			stateAwareResponseImpl ->
				stateAwareResponseImpl.removePublicRenderParameter(
					_NAME_PUBLIC),
			"old", null, supplier.get());
		_assertRenderParameters(
			stateAwareResponseImpl -> stateAwareResponseImpl.setRenderParameter(
				_NAME_PUBLIC, "new"),
			"old", "new", supplier.get());
		_assertRenderParameters(
			stateAwareResponseImpl ->
				stateAwareResponseImpl.setRenderParameters(
					HashMapBuilder.put(
						_NAME_PRIVATE, new String[] {"new"}
					).build()),
			"new", "old", supplier.get());
		_assertRenderParameters(
			stateAwareResponseImpl -> {
				MutableRenderParameters mutableRenderParameters =
					stateAwareResponseImpl.getRenderParameters();

				mutableRenderParameters.clearPrivate();
			},
			null, "old", supplier.get());
		_assertRenderParameters(
			stateAwareResponseImpl -> {
				MutableRenderParameters mutableRenderParameters =
					stateAwareResponseImpl.getRenderParameters();

				mutableRenderParameters.clearPublic();
			},
			"old", null, supplier.get());
		_assertRenderParameters(
			stateAwareResponseImpl -> {
				MutableRenderParameters mutableRenderParameters =
					stateAwareResponseImpl.getRenderParameters();

				mutableRenderParameters.removeParameter(_NAME_PRIVATE);
			},
			null, "old", supplier.get());
		_assertRenderParameters(
			stateAwareResponseImpl -> {
				MutableRenderParameters mutableRenderParameters =
					stateAwareResponseImpl.getRenderParameters();

				mutableRenderParameters.removeParameter(_NAME_PUBLIC);
			},
			"old", null, supplier.get());
	}

	private static final String _NAME_PRIVATE = RandomTestUtil.randomString();

	private static final String _NAME_PUBLIC =
		"a" + RandomTestUtil.randomString();

	private final Layout _layout = new LayoutImpl();
	private final Portlet _portlet = new PortletImpl(
		RandomTestUtil.randomLong(), RandomTestUtil.randomString());
	private String _publicRenderParameterName;

	private class TestActionRequestImpl extends ActionRequestImpl {

		@Override
		public HttpServletRequest getHttpServletRequest() {
			return _httpServletRequest;
		}

		@Override
		public long getPlid() {
			return _layout.getPlid();
		}

		@Override
		public Portlet getPortlet() {
			return _portlet;
		}

		@Override
		public RenderParameters getRenderParameters() {
			return new RenderParametersImpl(
				HashMapBuilder.put(
					_NAME_PRIVATE, new String[] {"old"}
				).put(
					_NAME_PUBLIC, new String[] {"old"}
				).build(),
				Collections.singleton(_NAME_PUBLIC), null);
		}

		private TestActionRequestImpl(HttpServletRequest httpServletRequest) {
			_httpServletRequest = httpServletRequest;
		}

		private final HttpServletRequest _httpServletRequest;

	}

}