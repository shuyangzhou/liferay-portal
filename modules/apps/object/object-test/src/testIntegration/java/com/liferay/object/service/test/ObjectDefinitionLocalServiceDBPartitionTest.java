/**
 * SPDX-FileCopyrightText: (c) 2024 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.object.service.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.object.constants.ObjectDefinitionConstants;
import com.liferay.object.deployer.ObjectDefinitionDeployer;
import com.liferay.object.field.builder.TextObjectFieldBuilder;
import com.liferay.object.model.ObjectDefinition;
import com.liferay.object.service.ObjectDefinitionLocalService;
import com.liferay.object.test.util.ObjectDefinitionTestUtil;
import com.liferay.petra.lang.SafeCloseable;
import com.liferay.portal.db.partition.util.DBPartitionUtil;
import com.liferay.portal.kernel.dao.db.DB;
import com.liferay.portal.kernel.dao.db.DBManagerUtil;
import com.liferay.portal.kernel.instance.PortalInstancePool;
import com.liferay.portal.kernel.model.Company;
import com.liferay.portal.kernel.model.CompanyConstants;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.module.util.SystemBundleUtil;
import com.liferay.portal.kernel.security.auth.CompanyInheritableThreadLocalCallable;
import com.liferay.portal.kernel.security.auth.CompanyThreadLocal;
import com.liferay.portal.kernel.security.permission.ResourceActionsUtil;
import com.liferay.portal.kernel.service.CompanyLocalService;
import com.liferay.portal.kernel.service.PortletLocalService;
import com.liferay.portal.kernel.service.ResourceActionLocalService;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.rule.AssumeTestRule;
import com.liferay.portal.kernel.test.rule.DeleteAfterTestRun;
import com.liferay.portal.kernel.test.util.CompanyTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.test.util.UserTestUtil;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.PropsValues;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.test.log.LogCapture;
import com.liferay.portal.test.log.LoggerTestUtil;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.util.PortalInstances;

import jakarta.portlet.Portlet;

import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import org.hibernate.engine.jdbc.spi.SqlExceptionHelper;

import org.junit.Assert;
import org.junit.Assume;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.osgi.framework.Constants;
import org.osgi.framework.FrameworkUtil;
import org.osgi.framework.ServiceReference;
import org.osgi.framework.ServiceRegistration;

/**
 * @author Carolina Barbosa
 */
@RunWith(Arquillian.class)
public class ObjectDefinitionLocalServiceDBPartitionTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new AggregateTestRule(
			new AssumeTestRule("assume"), new LiferayIntegrationTestRule());

	public static void assume() {
		Assume.assumeTrue(PropsValues.DATABASE_PARTITION_ENABLED);

		DB db = DBManagerUtil.getDB();

		Assume.assumeTrue(db.isSupportsDBPartition());
	}

	@Test
	public void testDeleteCompanyRemovesResourceActions() throws Exception {
		Company company = CompanyTestUtil.addCompany();

		ObjectDefinition objectDefinition = _publishObjectDefinition(company);

		String portletId = objectDefinition.getPortletId();

		boolean deleted = false;

		try {
			Assert.assertEquals(
				objectDefinition.getResourceName(),
				ResourceActionsUtil.getPortletRootModelResource(portletId));

			_companyLocalService.deleteCompany(company);

			deleted = true;

			Assert.assertNull(
				ResourceActionsUtil.getPortletRootModelResource(portletId));

			try (SafeCloseable safeCloseable = CompanyThreadLocal.lock(
					company.getCompanyId())) {

				Assert.assertNull(
					_portletLocalService.getPortletById(portletId));
			}

			_assertServiceReferencesCount(0, objectDefinition);
		}
		finally {
			if (!deleted) {
				_companyLocalService.deleteCompany(company);
			}
		}
	}

	@Test
	public void testDeployObjectDefinitions() throws Exception {
		Company company = CompanyTestUtil.addCompany();

		try {
			ObjectDefinition objectDefinition = _publishObjectDefinition(
				company);

			long serviceId = _getServiceId(objectDefinition);

			_objectDefinitionLocalService.deployObjectDefinitions(
				company.getCompanyId());

			Assert.assertEquals(serviceId, _getServiceId(objectDefinition));

			_objectDefinitionLocalService.undeployObjectDefinition(
				objectDefinition);

			_assertServiceReferencesCount(0, objectDefinition);

			PortalInstances.initCompany(company, true);

			_assertServiceReferencesCount(0, objectDefinition);

			_objectDefinitionLocalService.deployObjectDefinitions(
				company.getCompanyId());

			_assertServiceReferencesCount(1, objectDefinition);

			_objectDefinitionLocalService.undeployObjectDefinitions(
				company.getCompanyId());

			_assertServiceReferencesCount(0, objectDefinition);

			_objectDefinitionLocalService.deployObjectDefinitions(
				company.getCompanyId());

			_assertServiceReferencesCount(1, objectDefinition);
		}
		finally {
			_companyLocalService.deleteCompany(company);
		}
	}

	@Test
	public void testDeployObjectDefinitionsWhileDeletingCompany()
		throws Exception {

		Company company = CompanyTestUtil.addCompany();

		ObjectDefinition objectDefinition = _publishObjectDefinition(company);

		_objectDefinitionLocalService.undeployObjectDefinition(
			objectDefinition);

		CountDownLatch deployingCountDownLatch = new CountDownLatch(1);
		CountDownLatch releaseCountDownLatch = new CountDownLatch(1);

		Bundle bundle = FrameworkUtil.getBundle(
			ObjectDefinitionLocalServiceDBPartitionTest.class);

		BundleContext bundleContext = bundle.getBundleContext();

		ServiceRegistration<ObjectDefinitionDeployer> serviceRegistration =
			bundleContext.registerService(
				ObjectDefinitionDeployer.class,
				deployedObjectDefinition -> {
					if (deployedObjectDefinition.getObjectDefinitionId() ==
							objectDefinition.getObjectDefinitionId()) {

						deployingCountDownLatch.countDown();

						try {
							releaseCountDownLatch.await(2, TimeUnit.MINUTES);
						}
						catch (InterruptedException interruptedException) {
							throw new RuntimeException(interruptedException);
						}
					}

					return Collections.emptyList();
				},
				null);

		try (LogCapture logCapture1 = LoggerTestUtil.configureLog4JLogger(
				"com.liferay.portal.osgi.web.portlet.tracker.internal.osgi." +
					"util.tracker.PortletTracker",
				LoggerTestUtil.OFF);
			LogCapture logCapture2 = LoggerTestUtil.configureLog4JLogger(
				SqlExceptionHelper.class.getName(), LoggerTestUtil.OFF);
			SafeCloseable safeCloseable =
				CompanyThreadLocal.setCompanyIdWithSafeCloseable(
					CompanyConstants.SYSTEM)) {

			FutureTask<Void> deleteFutureTask = new FutureTask<>(
				new CompanyInheritableThreadLocalCallable<>(
					() -> {
						_companyLocalService.deleteCompany(company);

						return null;
					}));
			FutureTask<Void> deployFutureTask = new FutureTask<>(
				new CompanyInheritableThreadLocalCallable<>(
					() -> {
						_objectDefinitionLocalService.deployObjectDefinitions(
							company.getCompanyId());

						return null;
					}));

			try {
				Thread deployThread = new Thread(deployFutureTask);

				deployThread.start();

				Assert.assertTrue(
					deployingCountDownLatch.await(2, TimeUnit.MINUTES));

				Thread deleteThread = new Thread(deleteFutureTask);

				deleteThread.start();

				long deadline = System.currentTimeMillis() + 30000;

				while (DBPartitionUtil.hasDBPartition(company.getCompanyId()) &&
					   (System.currentTimeMillis() < deadline)) {

					Thread.sleep(500);
				}

				Assert.assertFalse(
					DBPartitionUtil.hasDBPartition(company.getCompanyId()));
			}
			finally {
				releaseCountDownLatch.countDown();

				try {
					deployFutureTask.get(2, TimeUnit.MINUTES);
				}
				catch (ExecutionException executionException) {
				}

				deleteFutureTask.get(2, TimeUnit.MINUTES);

				serviceRegistration.unregister();
			}

			_assertServiceReferencesCount(0, objectDefinition);

			Assert.assertNull(
				ResourceActionsUtil.getPortletRootModelResource(
					objectDefinition.getPortletId()));

			_objectDefinitionLocalService.deployObjectDefinitions(
				company.getCompanyId());

			_assertServiceReferencesCount(0, objectDefinition);
		}
	}

	@Test
	public void testGetClassName() throws Exception {
		ObjectDefinition objectDefinition1 = null;
		ObjectDefinition objectDefinition2 = null;

		try (SafeCloseable safeCloseable =
				CompanyThreadLocal.setCompanyIdWithSafeCloseable(
					TestPropsValues.getCompanyId())) {

			objectDefinition1 =
				ObjectDefinitionTestUtil.publishObjectDefinition();
		}

		try (SafeCloseable safeCloseable =
				CompanyThreadLocal.setCompanyIdWithSafeCloseable(
					PortalInstancePool.getDefaultCompanyId())) {

			User user = UserTestUtil.getAdminUser(
				PortalInstancePool.getDefaultCompanyId());

			objectDefinition2 =
				_objectDefinitionLocalService.addCustomObjectDefinition(
					null, user.getUserId(), 0, objectDefinition1.getClassName(),
					null, true, false, true, false, true, false, true, true,
					true, null, RandomTestUtil.randomLocaleStringMap(),
					objectDefinition1.getShortName(), null, null,
					RandomTestUtil.randomLocaleStringMap(), true,
					ObjectDefinitionConstants.SCOPE_COMPANY,
					ObjectDefinitionConstants.STORAGE_TYPE_DEFAULT,
					Collections.emptyList(),
					Collections.singletonList(
						new TextObjectFieldBuilder(
						).labelMap(
							RandomTestUtil.randomLocaleStringMap()
						).name(
							StringUtil.randomId()
						).build()),
					Collections.emptyList(), new ServiceContext());
		}

		Assert.assertNotEquals(
			objectDefinition1.getClassName(), objectDefinition2.getClassName());
	}

	@Test
	public void testPublishObjectDefinition() throws Exception {
		_objectDefinition = null;

		try (SafeCloseable safeCloseable =
				CompanyThreadLocal.setCompanyIdWithSafeCloseable(
					TestPropsValues.getCompanyId())) {

			_objectDefinition =
				ObjectDefinitionTestUtil.publishObjectDefinition(
					Collections.singletonList(
						new TextObjectFieldBuilder(
						).labelMap(
							RandomTestUtil.randomLocaleStringMap()
						).name(
							"a" + RandomTestUtil.randomString()
						).build()),
					ObjectDefinitionConstants.SCOPE_COMPANY,
					TestPropsValues.getUserId());
		}

		_assertResourceActionsCount(
			TestPropsValues.getCompanyId(), _objectDefinition, 4);
		_assertResourceActionsCount(
			PortalInstancePool.getDefaultCompanyId(), _objectDefinition, 0);
	}

	@Test
	public void testUndeployObjectDefinition() throws Exception {
		Company company = CompanyTestUtil.addCompany();

		ObjectDefinition objectDefinition = _publishObjectDefinition(company);

		_assertServiceReferencesCount(1, objectDefinition);

		try (SafeCloseable safeCloseable =
				CompanyThreadLocal.setCompanyIdWithSafeCloseable(
					PortalInstancePool.getDefaultCompanyId())) {

			_objectDefinitionLocalService.undeployObjectDefinition(
				objectDefinition);
		}

		_assertServiceReferencesCount(0, objectDefinition);

		_companyLocalService.deleteCompany(company);
	}

	@Test
	public void testUpdateClassNameWhenCompanyIsNotInPortalInstancePool()
		throws Exception {

		Company company = CompanyTestUtil.addCompany();

		try (SafeCloseable safeCloseable =
				CompanyThreadLocal.setCompanyIdWithSafeCloseable(
					company.getCompanyId())) {

			User user = UserTestUtil.getAdminUser(company.getCompanyId());

			ObjectDefinition objectDefinition =
				_objectDefinitionLocalService.addCustomObjectDefinition(
					null, user.getUserId(), 0, null, null, true, false, true,
					false, true, false, true, true, true, null,
					RandomTestUtil.randomLocaleStringMap(),
					"A" + RandomTestUtil.randomString(), null, null,
					RandomTestUtil.randomLocaleStringMap(), true,
					ObjectDefinitionConstants.SCOPE_COMPANY,
					ObjectDefinitionConstants.STORAGE_TYPE_DEFAULT,
					Collections.emptyList(),
					Collections.singletonList(
						new TextObjectFieldBuilder(
						).labelMap(
							RandomTestUtil.randomLocaleStringMap()
						).name(
							StringUtil.randomId()
						).build()),
					Collections.emptyList(), new ServiceContext());

			PortalInstancePool.remove(company.getCompanyId());

			ObjectDefinition updatedObjectDefinition =
				_objectDefinitionLocalService.updateClassName(
					objectDefinition.getObjectDefinitionId());

			Assert.assertNotEquals(
				objectDefinition.getClassName(),
				updatedObjectDefinition.getClassName());
		}
		finally {
			PortalInstancePool.add(company);

			_companyLocalService.deleteCompany(company);
		}
	}

	private void _assertResourceActionsCount(
		long companyId, ObjectDefinition objectDefinition,
		int resourceActionsCount) {

		try (SafeCloseable safeCloseable =
				CompanyThreadLocal.setCompanyIdWithSafeCloseable(companyId)) {

			Assert.assertEquals(
				resourceActionsCount,
				_resourceActionLocalService.getResourceActionsCount(
					objectDefinition.getClassName()));
		}
	}

	private void _assertServiceReferencesCount(
			int expectedCount, ObjectDefinition objectDefinition)
		throws Exception {

		Collection<ServiceReference<Portlet>> serviceReferences =
			_getServiceReferences(objectDefinition);

		Assert.assertEquals(
			serviceReferences.toString(), expectedCount,
			serviceReferences.size());
	}

	private long _getServiceId(ObjectDefinition objectDefinition)
		throws Exception {

		_assertServiceReferencesCount(1, objectDefinition);

		Collection<ServiceReference<Portlet>> serviceReferences =
			_getServiceReferences(objectDefinition);

		Iterator<ServiceReference<Portlet>> iterator =
			serviceReferences.iterator();

		ServiceReference<Portlet> serviceReference = iterator.next();

		return GetterUtil.getLong(
			serviceReference.getProperty(Constants.SERVICE_ID));
	}

	private Collection<ServiceReference<Portlet>> _getServiceReferences(
			ObjectDefinition objectDefinition)
		throws Exception {

		Bundle bundle = FrameworkUtil.getBundle(
			ObjectDefinitionLocalServiceDBPartitionTest.class);

		BundleContext bundleContext = bundle.getBundleContext();

		String portletId = SystemBundleUtil.escapeFilterValue(
			objectDefinition.getPortletId());

		return bundleContext.getServiceReferences(
			Portlet.class, "(jakarta.portlet.name=" + portletId + ")");
	}

	private ObjectDefinition _publishObjectDefinition(Company company)
		throws Exception {

		try (SafeCloseable safeCloseable =
				CompanyThreadLocal.setCompanyIdWithSafeCloseable(
					company.getCompanyId())) {

			User user = UserTestUtil.getAdminUser(company.getCompanyId());

			return ObjectDefinitionTestUtil.publishObjectDefinition(
				Collections.singletonList(
					new TextObjectFieldBuilder(
					).labelMap(
						RandomTestUtil.randomLocaleStringMap()
					).name(
						"a" + RandomTestUtil.randomString()
					).build()),
				ObjectDefinitionConstants.SCOPE_COMPANY, user.getUserId());
		}
	}

	@Inject
	private CompanyLocalService _companyLocalService;

	@DeleteAfterTestRun
	private ObjectDefinition _objectDefinition;

	@Inject
	private ObjectDefinitionLocalService _objectDefinitionLocalService;

	@Inject
	private PortletLocalService _portletLocalService;

	@Inject
	private ResourceActionLocalService _resourceActionLocalService;

}