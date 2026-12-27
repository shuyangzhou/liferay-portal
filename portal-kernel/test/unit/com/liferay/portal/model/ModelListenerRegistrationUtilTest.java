/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.model;

import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.model.BaseModel;
import com.liferay.portal.kernel.model.BaseModelListener;
import com.liferay.portal.kernel.model.Contact;
import com.liferay.portal.kernel.model.ModelListener;
import com.liferay.portal.kernel.model.ModelListenerRegistrationUtil;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.module.util.SystemBundleUtil;
import com.liferay.portal.kernel.util.HashMapDictionaryBuilder;
import com.liferay.portal.kernel.util.MapUtil;
import com.liferay.portal.test.log.LogCapture;
import com.liferay.portal.test.log.LogEntry;
import com.liferay.portal.test.log.LoggerTestUtil;

import java.util.Collection;
import java.util.Dictionary;
import java.util.Iterator;
import java.util.List;

import org.junit.Assert;
import org.junit.Test;

import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceReference;
import org.osgi.framework.ServiceRegistration;

/**
 * @author Leon Chi
 */
public class ModelListenerRegistrationUtilTest {

	@Test
	public void testGetModelListeners() {
		try (LogCapture logCapture = LoggerTestUtil.configureLog4JLogger(
				ModelListenerRegistrationUtil.class.getName(),
				LoggerTestUtil.WARN)) {

			BaseModelListener<Contact> baseModelListener =
				new BaseModelListener<Contact>() {
				};

			BundleContext bundleContext = SystemBundleUtil.getBundleContext();

			ServiceRegistration<ModelListener<?>> serviceRegistration =
				bundleContext.registerService(
					(Class<ModelListener<?>>)(Class<?>)ModelListener.class,
					baseModelListener, null);

			try {
				Assert.assertArrayEquals(
					new ModelListener[] {baseModelListener},
					ModelListenerRegistrationUtil.getModelListeners(
						Contact.class));

				List<LogEntry> logEntries = logCapture.getLogEntries();

				LogEntry logEntry = logEntries.get(0);

				Assert.assertEquals(
					LoggerTestUtil.WARN, logEntry.getPriority());

				Assert.assertEquals(
					logEntries.toString(), 1, logEntries.size());

				Class<?> clazz = baseModelListener.getClass();

				Assert.assertEquals(
					StringBundler.concat(
						"Add the service property model.class.name=",
						Contact.class.getName(), " to model listener ",
						clazz.getName()),
					logEntry.getMessage());

				Assert.assertNull(logEntry.getThrowable());
			}
			finally {
				serviceRegistration.unregister();
			}
		}
	}

	@Test
	public void testGetModelListenersWithComponentName() {
		try (LogCapture logCapture = LoggerTestUtil.configureLog4JLogger(
				ModelListenerRegistrationUtil.class.getName(),
				LoggerTestUtil.WARN)) {

			BaseModelListener<Contact> baseModelListener1 =
				new BaseModelListener<Contact>() {
				};

			BundleContext bundleContext = SystemBundleUtil.getBundleContext();

			ServiceRegistration<ModelListener<?>> serviceRegistration1 =
				bundleContext.registerService(
					(Class<ModelListener<?>>)(Class<?>)ModelListener.class,
					baseModelListener1,
					MapUtil.singletonDictionary(
						"component.name", "com.liferay.test.B"));

			BaseModelListener<Contact> baseModelListener2 =
				new BaseModelListener<Contact>() {
				};

			ServiceRegistration<ModelListener<?>> serviceRegistration2 =
				bundleContext.registerService(
					(Class<ModelListener<?>>)(Class<?>)ModelListener.class,
					baseModelListener2,
					MapUtil.singletonDictionary(
						"component.name", "com.liferay.test.A"));

			try {
				Assert.assertArrayEquals(
					new ModelListener[] {
						baseModelListener2, baseModelListener1
					},
					ModelListenerRegistrationUtil.getModelListeners(
						Contact.class));

				List<LogEntry> logEntries = logCapture.getLogEntries();

				LogEntry logEntry = logEntries.get(0);

				Assert.assertEquals(
					LoggerTestUtil.WARN, logEntry.getPriority());

				Assert.assertEquals(
					logEntries.toString(), 2, logEntries.size());

				Class<?> clazz = baseModelListener1.getClass();

				Assert.assertEquals(
					StringBundler.concat(
						"Add the service property model.class.name=",
						Contact.class.getName(), " to model listener ",
						clazz.getName()),
					logEntry.getMessage());

				Assert.assertNull(logEntry.getThrowable());

				logEntry = logEntries.get(1);

				Assert.assertEquals(
					LoggerTestUtil.WARN, logEntry.getPriority());

				clazz = baseModelListener2.getClass();

				Assert.assertEquals(
					StringBundler.concat(
						"Add the service property model.class.name=",
						Contact.class.getName(), " to model listener ",
						clazz.getName()),
					logEntry.getMessage());

				Assert.assertNull(logEntry.getThrowable());
			}
			finally {
				serviceRegistration1.unregister();
				serviceRegistration2.unregister();
			}
		}
	}

	@Test
	public void testGetModelListenersWithModelClassName() {
		BaseModelListener<Contact> baseModelListener =
			new BaseModelListener<Contact>() {
			};

		BundleContext bundleContext = SystemBundleUtil.getBundleContext();

		ServiceRegistration<ModelListener<?>> serviceRegistration =
			bundleContext.registerService(
				(Class<ModelListener<?>>)(Class<?>)ModelListener.class,
				baseModelListener,
				MapUtil.singletonDictionary(
					"model.class.name", User.class.getName()));

		try {
			Assert.assertArrayEquals(
				new ModelListener[0],
				ModelListenerRegistrationUtil.getModelListeners(Contact.class));
			Assert.assertArrayEquals(
				new ModelListener[] {baseModelListener},
				ModelListenerRegistrationUtil.getModelListeners(User.class));
		}
		finally {
			serviceRegistration.unregister();
		}
	}

	@Test
	public void testGetModelListenersWithNamesAndWithoutNames() {
		try (LogCapture logCapture = LoggerTestUtil.configureLog4JLogger(
				ModelListenerRegistrationUtil.class.getName(),
				LoggerTestUtil.WARN)) {

			BaseModelListener<Contact> baseModelListener1 =
				new BaseModelListener<Contact>() {
				};

			ServiceRegistration<ModelListener<?>> serviceRegistration1 =
				_register(baseModelListener1, null);

			BaseModelListener<Contact> baseModelListener2 =
				new BaseModelListener<Contact>() {
				};

			ServiceRegistration<ModelListener<?>> serviceRegistration2 =
				_register(
					baseModelListener2,
					HashMapDictionaryBuilder.<String, Object>put(
						"bean.id", "com.liferay.test.0"
					).put(
						"component.name", "com.liferay.test.B"
					).build());

			BaseModelListener<Contact> baseModelListener3 =
				new BaseModelListener<Contact>() {
				};

			ServiceRegistration<ModelListener<?>> serviceRegistration3 =
				_register(
					baseModelListener3,
					MapUtil.singletonDictionary(
						"bean.id", "com.liferay.test.A"));

			try {
				Assert.assertArrayEquals(
					new ModelListener[] {
						baseModelListener3, baseModelListener2,
						baseModelListener1
					},
					ModelListenerRegistrationUtil.getModelListeners(
						Contact.class));

				List<LogEntry> logEntries = logCapture.getLogEntries();

				Assert.assertEquals(
					logEntries.toString(), 0, logEntries.size());
			}
			finally {
				serviceRegistration1.unregister();
				serviceRegistration2.unregister();
				serviceRegistration3.unregister();
			}
		}
	}

	@Test
	public void testGetModelListenersWithSameName() {
		try (LogCapture logCapture = LoggerTestUtil.configureLog4JLogger(
				ModelListenerRegistrationUtil.class.getName(),
				LoggerTestUtil.WARN)) {

			BaseModelListener<Contact> baseModelListener1 =
				new BaseModelListener<Contact>() {
				};

			ServiceRegistration<ModelListener<?>> serviceRegistration1 =
				_register(
					baseModelListener1,
					MapUtil.singletonDictionary(
						"component.name", "com.liferay.test.A"));

			BaseModelListener<Contact> baseModelListener2 =
				new BaseModelListener<Contact>() {
				};

			ServiceRegistration<ModelListener<?>> serviceRegistration2 =
				_register(
					baseModelListener2,
					MapUtil.singletonDictionary(
						"component.name", "com.liferay.test.A"));

			try {
				Assert.assertArrayEquals(
					new ModelListener[] {
						baseModelListener2, baseModelListener1
					},
					ModelListenerRegistrationUtil.getModelListeners(
						Contact.class));

				List<LogEntry> logEntries = logCapture.getLogEntries();

				Assert.assertEquals(
					logEntries.toString(), 0, logEntries.size());
			}
			finally {
				serviceRegistration1.unregister();
				serviceRegistration2.unregister();
			}
		}
	}

	@Test
	public void testGetModelListenersWithUnknownModelClass() {
		try (LogCapture logCapture = LoggerTestUtil.configureLog4JLogger(
				ModelListenerRegistrationUtil.class.getName(),
				LoggerTestUtil.WARN)) {

			BundleContext bundleContext = SystemBundleUtil.getBundleContext();

			ServiceRegistration<ModelListener<?>> serviceRegistration =
				bundleContext.registerService(
					(Class<ModelListener<?>>)(Class<?>)ModelListener.class,
					new GenericModelListener<Contact>(), null);

			try {
				Assert.assertArrayEquals(
					new ModelListener[0],
					ModelListenerRegistrationUtil.getModelListeners(
						Contact.class));

				List<LogEntry> logEntries = logCapture.getLogEntries();

				LogEntry logEntry = logEntries.get(0);

				Assert.assertEquals(
					LoggerTestUtil.WARN, logEntry.getPriority());
				Assert.assertEquals(
					"Unable to determine the model class of model listener " +
						GenericModelListener.class.getName(),
					logEntry.getMessage());
				Assert.assertNull(logEntry.getThrowable());

				Assert.assertEquals(
					logEntries.toString(), 1, logEntries.size());
			}
			finally {
				serviceRegistration.unregister();
			}
		}
	}

	@Test
	public void testGetModelListenersWithoutNames() {
		try (LogCapture logCapture = LoggerTestUtil.configureLog4JLogger(
				ModelListenerRegistrationUtil.class.getName(),
				LoggerTestUtil.WARN)) {

			BaseModelListener<Contact> baseModelListener1 =
				new BaseModelListener<Contact>() {
				};

			ServiceRegistration<ModelListener<?>> serviceRegistration1 =
				_register(baseModelListener1, null);

			BaseModelListener<Contact> baseModelListener2 =
				new BaseModelListener<Contact>() {
				};

			ServiceRegistration<ModelListener<?>> serviceRegistration2 =
				_register(baseModelListener2, null);

			BaseModelListener<Contact> baseModelListener3 =
				new BaseModelListener<Contact>() {
				};

			ServiceRegistration<ModelListener<?>> serviceRegistration3 =
				_register(baseModelListener3, null);

			try {
				Assert.assertArrayEquals(
					new ModelListener[] {
						baseModelListener3, baseModelListener2,
						baseModelListener1
					},
					ModelListenerRegistrationUtil.getModelListeners(
						Contact.class));

				List<LogEntry> logEntries = logCapture.getLogEntries();

				Assert.assertEquals(
					logEntries.toString(), 0, logEntries.size());
			}
			finally {
				serviceRegistration1.unregister();
				serviceRegistration2.unregister();
				serviceRegistration3.unregister();
			}
		}
	}

	@Test
	public void testRegister() throws Exception {
		BaseModelListener<Contact> baseModelListener =
			new BaseModelListener<Contact>() {
			};

		ModelListenerRegistrationUtil.register(baseModelListener);

		try {
			BundleContext bundleContext = SystemBundleUtil.getBundleContext();

			Collection<ServiceReference<ModelListener<?>>> serviceReferences =
				bundleContext.getServiceReferences(
					(Class<ModelListener<?>>)(Class<?>)ModelListener.class,
					"(model.class.name=" + Contact.class.getName() + ")");

			Assert.assertEquals(
				serviceReferences.toString(), 1, serviceReferences.size());

			Iterator<ServiceReference<ModelListener<?>>> iterator =
				serviceReferences.iterator();

			ServiceReference<ModelListener<?>> serviceReference =
				iterator.next();

			Assert.assertNull(serviceReference.getProperty("component.name"));
		}
		finally {
			ModelListenerRegistrationUtil.unregister(baseModelListener);
		}
	}

	@Test
	public void testRegisterWithBundleContext() {
		BaseModelListener<Contact> baseModelListener =
			new BaseModelListener<Contact>() {
			};

		ServiceRegistration<ModelListener<Contact>> serviceRegistration =
			ModelListenerRegistrationUtil.register(
				SystemBundleUtil.getBundleContext(), baseModelListener, null);

		try {
			ServiceReference<ModelListener<Contact>> serviceReference =
				serviceRegistration.getReference();

			Assert.assertNull(serviceReference.getProperty("component.name"));
			Assert.assertEquals(
				Contact.class.getName(),
				serviceReference.getProperty("model.class.name"));

			Assert.assertArrayEquals(
				new ModelListener[] {baseModelListener},
				ModelListenerRegistrationUtil.getModelListeners(Contact.class));
		}
		finally {
			serviceRegistration.unregister();
		}

		Assert.assertArrayEquals(
			new ModelListener[0],
			ModelListenerRegistrationUtil.getModelListeners(Contact.class));
	}

	@Test
	public void testRegisterWithBundleContextAndProperties() {
		BaseModelListener<Contact> baseModelListener =
			new BaseModelListener<Contact>() {
			};

		ServiceRegistration<ModelListener<Contact>> serviceRegistration =
			ModelListenerRegistrationUtil.register(
				SystemBundleUtil.getBundleContext(), baseModelListener,
				MapUtil.singletonDictionary("key", "value"));

		try {
			ServiceReference<ModelListener<Contact>> serviceReference =
				serviceRegistration.getReference();

			Assert.assertNull(serviceReference.getProperty("component.name"));
			Assert.assertEquals("value", serviceReference.getProperty("key"));
			Assert.assertEquals(
				Contact.class.getName(),
				serviceReference.getProperty("model.class.name"));
		}
		finally {
			serviceRegistration.unregister();
		}
	}

	private ServiceRegistration<ModelListener<?>> _register(
		ModelListener<?> modelListener, Dictionary<String, ?> properties) {

		BundleContext bundleContext = SystemBundleUtil.getBundleContext();

		return bundleContext.registerService(
			(Class<ModelListener<?>>)(Class<?>)ModelListener.class,
			modelListener,
			HashMapDictionaryBuilder.<String, Object>put(
				"model.class.name", Contact.class.getName()
			).put(
				"service.bundleid", 1L
			).putAll(
				properties
			).build());
	}

	private static class GenericModelListener<T extends BaseModel<T>>
		extends BaseModelListener<T> {
	}

}