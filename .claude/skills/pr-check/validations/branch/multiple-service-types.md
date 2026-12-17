# Multiple Service Types

Catches one service object registered under several service types. Such an object is one instance behind several unrelated contracts: a consumer of one type can reach the others, the registrations share one lifecycle, and the object cannot be split or replaced without touching every consumer. Each service object is registered under one service type. The check judges every changed Java file as a whole, not only its added lines, because a type added inside an existing array or a `service` attribute far below `@Component(` never shows up next to the annotation in a diff hunk. It reports:

- A `@Component` whose `service` attribute lists more than one type.
- A qualified `registerService(` call, such as `bundleContext.registerService(`, whose service types are an array literal with more than one element, an array variable whose declaration is not a literal with at most one element, or a computed array such as `names.toArray(new String[0])`. An unqualified `registerService(` call is a helper method of the class, not an OSGi registration, so it is not reported.
- The same object passed to `registerService` under two different types: `this` or a field anywhere in the file, any other name within one member of the class.
- A `@Component` with a `service` attribute that also registers `this` through `registerService`.
- A hand-written `AopService` whose `getAopInterfaces` returns more than one type, or that implements more than one interface besides `AopService` without overriding `getAopInterfaces`. `AopServiceManager` registers the proxy under every one of them.

It also reports a `source-formatter-suppressions.xml` line the branch adds that suppresses `JavaServiceTypesCheck`, or that suppresses `JavaComponentAnnotationsCheck` for every file of a module (`files=".*"`). A module-wide suppression of `JavaComponentAnnotationsCheck` is how a component with two service types reached a branch unnoticed before.

## Source Formatter Candidate

This validation stands in for a Source Formatter check. Source Formatter catches the same code at format time and in CI without a pr-check run, so the check is the intended home of this rule, and this validation is the guard until it lands. When the check lands in `modules/util/source-formatter`, delete this file and its entry in `SKILL.md`.

- Check: `JavaServiceTypesCheck`
- Source Formatter pull request: https://github.com/ling-alan-huang/liferay-portal/pull/<number>
- Ticket: LPD-X

## Match

`(\.java|source-formatter-suppressions\.xml)$ &! ^modules/third-party/`

## Allowed Files

The files below register one object under several service types on master today. They are the same files the check lists in `source.check.JavaServiceTypesCheck.allowedFileNames`, and the command also reads that property from `source-formatter.properties` once it exists, so both guards share one list. Each entry is the path of a `.java` file, never a directory. The list only shrinks: the change that fixes a file removes its entry here and from the property.

Service Builder output is generated and skipped. The framework publishers that register a bean or proxy under every interface it implements, `AopServiceRegistrar`, `ModuleFrameworkImpl`, `ApplicationContextServicePublisherUtil`, `PortletContextLoaderListener`, and `WabBundleProcessor`, and the test `BundleContextWrapper` that passes a caller's array through, are listed by file like every other entry.

```text
modules/apps/adaptive-media/adaptive-media-document-library-thumbnails-test/src/testIntegration/java/com/liferay/adaptive/media/document/library/thumbnails/internal/osgi/commands/test/ThumbnailsOSGiCommandsTest.java
modules/apps/configuration-admin/configuration-admin-web/src/main/java/com/liferay/configuration/admin/web/internal/search/ConfigurationModelIndexer.java
modules/apps/data-engine/data-engine-rest-test/src/testIntegration/java/com/liferay/data/engine/rest/resource/v2_0/test/util/content/type/TestDataDefinitionContentType.java
modules/apps/export-import/export-import-changeset-service/src/main/java/com/liferay/exportimport/changeset/internal/manager/ChangesetManagerImpl.java
modules/apps/export-import/export-import-service/src/main/java/com/liferay/exportimport/internal/controller/PortletExportControllerImpl.java
modules/apps/export-import/export-import-service/src/main/java/com/liferay/exportimport/internal/controller/PortletImportControllerImpl.java
modules/apps/feature-flag/feature-flag-web/src/main/java/com/liferay/feature/flag/web/internal/feature/flag/FeatureFlagsBagProviderImpl.java
modules/apps/fragment/fragment-renderer-react-impl/src/main/java/com/liferay/fragment/renderer/react/internal/model/listener/FragmentEntryLinkModelListener.java
modules/apps/frontend-js/frontend-js-portlet-extender/src/main/java/com/liferay/frontend/js/portlet/extender/internal/JSPortletExtender.java
modules/apps/headless/headless-builder/headless-builder-impl/src/main/java/com/liferay/headless/builder/internal/application/publisher/APIApplicationPublisherImpl.java
modules/apps/mail/mail-messaging-impl/src/main/java/com/liferay/mail/messaging/internal/MailServiceImpl.java
modules/apps/mcp/mcp-server-rest-impl/src/main/java/com/liferay/mcp/server/rest/internal/cache/MCPServerCacheManagerImpl.java
modules/apps/mcp/mcp-server-rest-impl/src/main/java/com/liferay/mcp/server/rest/internal/search/index/MCPToolIndexInvalidatorImpl.java
modules/apps/oauth2-provider/oauth2-provider-jsonws/src/main/java/com/liferay/oauth2/provider/jsonws/internal/service/access/policy/scope/SAPEntryScopeDescriptorFinderRegistrator.java
modules/apps/oauth2-provider/oauth2-provider-rest/src/main/java/com/liferay/oauth2/provider/rest/internal/endpoint/json/message/body/OAuthJSONProviderComponent.java
modules/apps/oauth2-provider/oauth2-provider-scope-impl/src/main/java/com/liferay/oauth2/provider/scope/internal/jaxrs/feature/LiferayOAuth2OSGiFeature.java
modules/apps/oauth2-provider/oauth2-provider-shortcut/src/main/java/com/liferay/oauth2/provider/shortcut/internal/instance/lifecycle/AnalyticsCloudInitialRequestPortalInstanceLifecycleListener.java
modules/apps/object/object-service/src/main/java/com/liferay/object/internal/deployer/ObjectDefinitionDeployerImpl.java
modules/apps/object/object-service/src/main/java/com/liferay/object/service/impl/ObjectDefinitionLocalServiceImpl.java
modules/apps/object/object-service/src/main/java/com/liferay/object/service/impl/ObjectLayoutTabLocalServiceImpl.java
modules/apps/portal/portal-aop-impl/src/main/java/com/liferay/portal/aop/internal/AopServiceRegistrar.java
modules/apps/portal/portal-instance-lifecycle-impl/src/main/java/com/liferay/portal/instance/lifecycle/internal/PortalInstanceLifecycleListenerManagerImpl.java
modules/apps/portal/portal-spring-extender-impl/src/main/java/com/liferay/portal/spring/extender/internal/bean/ApplicationContextServicePublisherUtil.java
modules/apps/portal-remote/portal-remote-jaxrs-whiteboard-jaxb-json/src/main/java/com/liferay/portal/remote/jaxrs/whiteboard/jaxb/json/internal/JacksonJsonProviderRegistrator.java
modules/apps/portal-search-elasticsearch8/portal-search-elasticsearch8-impl/src/main/java/com/liferay/portal/search/elasticsearch8/internal/connection/ElasticsearchConnectionManager.java
modules/apps/portal-search-elasticsearch9/portal-search-elasticsearch9-impl/src/main/java/com/liferay/portal/search/elasticsearch9/internal/connection/ElasticsearchConnectionManager.java
modules/apps/static/portal-configuration/portal-configuration-persistence-impl/src/main/java/com/liferay/portal/configuration/persistence/internal/activator/ConfigurationPersistenceImplBundleActivator.java
modules/apps/static/portal-k8s-agent/portal-k8s-agent-impl/src/main/java/com/liferay/portal/k8s/agent/internal/AgentPortalK8sConfigMapModifier.java
modules/apps/static/portal-k8s-agent/portal-k8s-agent-impl/src/main/java/com/liferay/portal/k8s/agent/internal/RoutesPortalK8sConfigMapModifier.java
modules/apps/static/portal-osgi-web/portal-osgi-web-portlet-container-test/src/testIntegration/java/com/liferay/portal/osgi/web/portlet/container/test/BasePortletContainerTestCase.java
modules/apps/static/portal-osgi-web/portal-osgi-web-servlet-context-helper-impl/src/main/java/com/liferay/portal/osgi/web/servlet/context/helper/internal/ServletContextHelperRegistrationImpl.java
modules/apps/static/portal-osgi-web/portal-osgi-web-wab-extender/src/main/java/com/liferay/portal/osgi/web/wab/extender/internal/PortletContextLoaderListener.java
modules/apps/static/portal-osgi-web/portal-osgi-web-wab-extender/src/main/java/com/liferay/portal/osgi/web/wab/extender/internal/WabBundleProcessor.java
modules/apps/view-count/view-count-service/src/main/java/com/liferay/view/count/service/impl/ViewCountEntryLocalServiceImpl.java
modules/core/osgi-service-tracker-collections-test/src/testIntegration/java/com/liferay/osgi/service/tracker/collections/map/test/BundleContextWrapper.java
modules/core/portal-bootstrap/src/main/java/com/liferay/portal/bootstrap/ModuleFrameworkImpl.java
modules/dxp/apps/multi-factor-authentication/multi-factor-authentication-fido2-web/src/main/java/com/liferay/multi/factor/authentication/fido2/web/internal/checker/FIDO2BrowserSetupMFAChecker.java
modules/dxp/apps/multi-factor-authentication/multi-factor-authentication-timebased-otp-web/src/main/java/com/liferay/multi/factor/authentication/timebased/otp/web/internal/checker/TimeBasedOTPBrowserSetupMFAChecker.java
modules/dxp/apps/portal-workflow/portal-workflow-metrics-service/src/main/java/com/liferay/portal/workflow/metrics/internal/search/index/reindexer/InstanceWorkflowMetricsReindexer.java
modules/dxp/apps/portal-workflow/portal-workflow-metrics-service/src/main/java/com/liferay/portal/workflow/metrics/internal/search/index/reindexer/NodeWorkflowMetricsReindexer.java
modules/dxp/apps/portal-workflow/portal-workflow-metrics-service/src/main/java/com/liferay/portal/workflow/metrics/internal/search/index/reindexer/ProcessWorkflowMetricsReindexer.java
modules/dxp/apps/portal-workflow/portal-workflow-metrics-service/src/main/java/com/liferay/portal/workflow/metrics/internal/search/index/reindexer/SLAInstanceResultWorkflowMetricsReindexer.java
modules/dxp/apps/portal-workflow/portal-workflow-metrics-service/src/main/java/com/liferay/portal/workflow/metrics/internal/search/index/reindexer/SLATaskResultWorkflowMetricsReindexer.java
modules/dxp/apps/portal-workflow/portal-workflow-metrics-service/src/main/java/com/liferay/portal/workflow/metrics/internal/search/index/reindexer/TaskWorkflowMetricsReindexer.java
modules/dxp/apps/portal-workflow/portal-workflow-metrics-service/src/main/java/com/liferay/portal/workflow/metrics/internal/search/index/reindexer/TransitionWorkflowMetricsReindexer.java
workspaces/liferay-osbfaro-workspace/modules/osb-faro-web/src/main/java/com/liferay/osb/faro/web/internal/activator/OAuth2AuthorizationExpandoPortalInstanceLifecycleListener.java
workspaces/liferay-osbfaro-workspace/modules/osb-faro-web/src/main/java/com/liferay/osb/faro/web/internal/controller/asah/ChannelFaroController.java
workspaces/liferay-osbfaro-workspace/modules/osb-faro-web/src/main/java/com/liferay/osb/faro/web/internal/controller/contacts/AccountFaroController.java
workspaces/liferay-osbfaro-workspace/modules/osb-faro-web/src/main/java/com/liferay/osb/faro/web/internal/controller/contacts/ActivityFaroController.java
workspaces/liferay-osbfaro-workspace/modules/osb-faro-web/src/main/java/com/liferay/osb/faro/web/internal/controller/contacts/DataSourceFaroController.java
workspaces/liferay-osbfaro-workspace/modules/osb-faro-web/src/main/java/com/liferay/osb/faro/web/internal/controller/contacts/FieldFaroController.java
workspaces/liferay-osbfaro-workspace/modules/osb-faro-web/src/main/java/com/liferay/osb/faro/web/internal/controller/contacts/FieldMappingFaroController.java
workspaces/liferay-osbfaro-workspace/modules/osb-faro-web/src/main/java/com/liferay/osb/faro/web/internal/controller/contacts/IndividualFaroController.java
workspaces/liferay-osbfaro-workspace/modules/osb-faro-web/src/main/java/com/liferay/osb/faro/web/internal/controller/contacts/IndividualSegmentFaroController.java
workspaces/liferay-osbfaro-workspace/modules/osb-faro-web/src/main/java/com/liferay/osb/faro/web/internal/controller/contacts/InterestFaroController.java
workspaces/liferay-osbfaro-workspace/modules/osb-faro-web/src/main/java/com/liferay/osb/faro/web/internal/controller/contacts/PagesVisitedFaroController.java
workspaces/liferay-osbfaro-workspace/modules/osb-faro-web/src/main/java/com/liferay/osb/faro/web/internal/controller/contacts/SessionFaroController.java
workspaces/liferay-osbfaro-workspace/modules/osb-faro-web/src/main/java/com/liferay/osb/faro/web/internal/controller/main/BlockedKeywordsFaroController.java
workspaces/liferay-osbfaro-workspace/modules/osb-faro-web/src/main/java/com/liferay/osb/faro/web/internal/controller/main/CatalogFaroController.java
workspaces/liferay-osbfaro-workspace/modules/osb-faro-web/src/main/java/com/liferay/osb/faro/web/internal/controller/main/ChannelFaroController.java
workspaces/liferay-osbfaro-workspace/modules/osb-faro-web/src/main/java/com/liferay/osb/faro/web/internal/controller/main/DefinitionsFaroController.java
workspaces/liferay-osbfaro-workspace/modules/osb-faro-web/src/main/java/com/liferay/osb/faro/web/internal/controller/main/IssueFaroController.java
workspaces/liferay-osbfaro-workspace/modules/osb-faro-web/src/main/java/com/liferay/osb/faro/web/internal/controller/main/NotificationFaroController.java
workspaces/liferay-osbfaro-workspace/modules/osb-faro-web/src/main/java/com/liferay/osb/faro/web/internal/controller/main/OAuth2FaroController.java
workspaces/liferay-osbfaro-workspace/modules/osb-faro-web/src/main/java/com/liferay/osb/faro/web/internal/controller/main/PreferencesFaroController.java
```

## Command

This check is static and needs no build. It walks each changed file the match selects and skips a file the branch deletes.

For a `source-formatter-suppressions.xml`, it reads the lines the branch adds and reports each one whose `checks` attribute names `JavaServiceTypesCheck`, or names `JavaComponentAnnotationsCheck` with `files=".*"`.

For a Java file, it skips generated files and files that mention neither `registerService`, a `service = {` array, nor `AopService`, then scans the file at `HEAD`. The scan blanks out comments, string literals, and text blocks first, so a property value such as `"service = {...}"` or a commented out registration is not read as code. A generated file carries the `@generated` Javadoc marker or the `@Generated` annotation; the match ignores case and is anchored to a Javadoc tag or an annotation, so a class that only mentions the word in prose is still scanned.

A file in the allowed list is not skipped outright. The scan runs on it at `HEAD` and at the merge base, and only messages that are new at `HEAD` are reported, so a branch that adds a third type to an allowed file is still caught, while one that only edits the file elsewhere passes. Line numbers are left out of that comparison so that moved code does not count as new.

Each finding prints as `<path>:<line>: <message>`.

```bash
SCAN='
	function close_of(s, open,    c, ch, depth, k) {
		depth = 0

		for (k = open; k <= length(s); k++) {
			ch = substr(s, k, 1)

			if ((ch == "(") || (ch == "[") || (ch == "{")) {
				depth++
			}
			else if ((ch == ")") || (ch == "]") || (ch == "}")) {
				depth--

				if (depth == 0) {
					return k
				}
			}
		}

		return 0
	}

	function line_of(pos,    prefix) {
		prefix = substr(code, 1, pos)

		return gsub(/\n/, "\n", prefix)
	}

	function names(s,    count, i, item, parts, result) {
		count = split_top(s, parts)
		result = ""

		for (i = 1; i <= count; i++) {
			item = parts[i]

			sub(/\.class\.getName\(\)$/, "", item)
			sub(/\.class$/, "", item)

			result = result ((result == "") ? "" : ", ") item
		}

		return result
	}

	function normalize(s) {
		gsub(/[ \t\n]+/, " ", s)
		sub(/^ /, "", s)
		sub(/ $/, "", s)

		return s
	}

	function report(pos, message) {
		print file ":" line_of(pos) ": " message
	}

	function split_top(s, parts,    ch, count, depth, item, k) {
		split("", parts)

		count = 0
		depth = 0
		item = ""

		for (k = 1; k <= length(s); k++) {
			ch = substr(s, k, 1)

			if ((ch == "(") || (ch == "[") || (ch == "{") || (ch == "<")) {
				depth++
			}
			else if ((ch == ")") || (ch == "]") || (ch == "}") || ((ch == ">") && (substr(s, k - 1, 1) != "-"))) {
				depth--
			}
			else if ((ch == ",") && (depth == 0)) {
				item = normalize(item)

				if (item != "") {
					parts[++count] = item
				}

				item = ""

				continue
			}

			item = item ch
		}

		item = normalize(item)

		if (item != "") {
			parts[++count] = item
		}

		return count
	}

	function scan(    annotation, aop, args, closing, componentTypes, count, declaration, end, first, i, interfaces, key, remaining, rest, second, seen, start, types) {
		split("", seen)

		componentTypes = ""

		if ((index(code, "import org.osgi.service.component.annotations.Component;") > 0) && match(code, /\n@Component\(/)) {
			start = RSTART + 1
			closing = close_of(code, start + 10)
			annotation = substr(code, start, closing - start + 1)

			if (match(annotation, /[^A-Za-z0-9_.]service[ \t\n]*=[ \t\n]*/)) {
				rest = substr(annotation, RSTART + RLENGTH)

				if (substr(rest, 1, 1) == "{") {
					rest = substr(rest, 2, close_of(rest, 1) - 2)
				}
				else {
					match(rest, /^[A-Za-z0-9_.]+\.class/)

					rest = substr(rest, 1, RLENGTH)
				}

				count = split_top(rest, types)

				if (count > 0) {
					componentTypes = names(rest)
				}

				if (count > 1) {
					report(start, "the @Component \"service\" attribute lists several service types (" componentTypes ")")
				}
			}
		}

		remaining = code
		end = 0

		while (match(remaining, /\.[ \t\n]*registerService\(/)) {
			start = end + RSTART + RLENGTH - 16
			end = end + RSTART + RLENGTH - 1
			remaining = substr(code, end + 1)

			closing = close_of(code, end)
			count = split_top(substr(code, end + 1, closing - end - 1), args)

			if (count < 2) {
				continue
			}

			first = args[1]
			second = args[2]

			if (match(first, /^new (String|Class(<[^>]*>)?) ?\[\] ?\{/)) {
				rest = substr(first, RLENGTH + 1, close_of(first, RLENGTH) - RLENGTH - 1)

				if (split_top(rest, types) > 1) {
					report(start, "\"registerService\" is called with several service types (" names(rest) ")")
				}
			}
			else if (first ~ /\.toArray\(new (String|Class(<[^>]*>)?) ?\[[0-9]*\]\)$/) {
				report(start, "\"registerService\" is called with the service type array \"" first "\"")
			}
			else if (first ~ /^[A-Za-z_][A-Za-z0-9_]*$/) {
				if (match(code, "(String|Class(<[^>]*>)?)[ \t\n]*\\[\\][ \t\n]+" first "[^A-Za-z0-9_]")) {
					declaration = substr(code, RSTART + RLENGTH - 1)

					if (match(declaration, /^[ \t\n]*=[ \t\n]*(new (String|Class(<[^>]*>)?) ?\[\] ?)?\{/)) {
						declaration = substr(declaration, RLENGTH)

						if (split_top(substr(declaration, 2, close_of(declaration, 1) - 2), types) > 1) {
							report(start, "\"registerService\" is called with the service type array \"" first "\"")
						}
					}
					else {
						report(start, "\"registerService\" is called with the service type array \"" first "\"")
					}
				}
			}

			if ((second == "this") && (componentTypes != "")) {
				report(start, "the @Component registered as " componentTypes " also registers \"this\" as " names(first))
			}

			if ((second == "null") || (second ~ /^new /)) {
				continue
			}

			key = second

			if ((second != "this") && (second !~ /^_[a-z][A-Za-z0-9_]*$/)) {
				key = second "#" member_of(start)
			}

			if ((key SUBSEP first) in seen) {
				continue
			}

			seen[key SUBSEP first] = 1

			if (!(key in seen)) {
				seen[key] = first

				continue
			}

			if (seen[key] != "") {
				report(start, "\"" second "\" is registered as " names(seen[key]) " and as " names(first))

				seen[key] = ""
			}
		}

		if (match(code, /Class<\?>\[\] getAopInterfaces\(\)[ \t\n]*\{[ \t\n]*return new Class<\?>\[\][ \t\n]*\{/)) {
			start = RSTART
			rest = substr(code, RSTART + RLENGTH - 1)
			rest = substr(rest, 2, close_of(rest, 1) - 2)

			if (split_top(rest, types) > 1) {
				report(start, "\"getAopInterfaces\" returns several service types (" names(rest) ")")
			}
		}
		else if ((index(code, "getAopInterfaces()") == 0) && match(code, /\npublic (abstract |final )?class [^{]*\{/)) {
			start = RSTART + 1
			rest = substr(code, RSTART, RLENGTH - 1)

			if (match(rest, /[ \t\n]implements[ \t\n]/)) {
				count = split_top(substr(rest, RSTART + RLENGTH), interfaces)
				aop = 0
				rest = ""

				for (i = 1; i <= count; i++) {
					if (interfaces[i] == "AopService") {
						aop = 1
					}
					else {
						rest = rest ((rest == "") ? "" : ", ") interfaces[i]
					}
				}

				if (aop && (count > 2)) {
					report(start, "the AopService implements several service types (" rest ") without overriding \"getAopInterfaces\"")
				}
			}
		}
	}

	function member_of(pos,    k, last) {
		last = 0

		for (k = 1; k <= members; k++) {
			if (member[k] < pos) {
				last = member[k]
			}
		}

		return last
	}

	FNR == 1 {
		if (NR > 1) {
			scan()
		}

		code = ""
		comment = 0
		file = FILENAME
		members = 0
		split("", member)
		textBlock = 0
	}

	{
		line = $0
		masked = ""

		for (c = 1; c <= length(line); c++) {
			ch = substr(line, c, 1)
			two = substr(line, c, 2)

			if (comment) {
				if (two == "*/") {
					comment = 0
					masked = masked "  "
					c++
				}
				else {
					masked = masked " "
				}

				continue
			}

			if (textBlock) {
				if (substr(line, c, 3) == "\"\"\"") {
					textBlock = 0
					masked = masked "   "
					c += 2
				}
				else {
					masked = masked " "
				}

				continue
			}

			if (two == "//") {
				break
			}

			if (two == "/*") {
				comment = 1
				masked = masked "  "
				c++
			}
			else if (substr(line, c, 3) == "\"\"\"") {
				textBlock = 1
				masked = masked "   "
				c += 2
			}
			else if ((ch == "\"") || (ch == "\047")) {
				masked = masked ch

				for (c++; (c <= length(line)) && (substr(line, c, 1) != ch); c++) {
					if (substr(line, c, 1) == "\\") {
						masked = masked " "
						c++
					}

					masked = masked " "
				}

				masked = masked ch
			}
			else {
				masked = masked ch
			}
		}

		if (line ~ /^\t}$/) {
			member[++members] = length(code) + 1
		}

		code = code "\n" masked
	}

	END {
		if (NR > 0) {
			scan()
		}
	}
'

ALLOWED=$(
	awk '
		/^## Allowed Files$/ {
			section = 1
		}

		section && /^```/ {
			if (inside) {
				exit
			}

			inside = 1

			next
		}

		inside && NF {
			print $1
		}
	' "${VALIDATION_FILE}"

	if [[ -f source-formatter.properties ]]
	then
		awk '
			/^[[:space:]]*source\.check\.JavaServiceTypesCheck\.allowedFileNames=/ {
				inside = 1

				next
			}

			inside {
				line = $0

				gsub(/[[:space:],\\]/, "", line)

				if (line != "") {
					print line
				}

				if ($0 !~ /\\$/) {
					exit
				}
			}
		' source-formatter.properties
	fi
)

FINDINGS=$(
	bash "${SKILL_DIR}/select_paths.sh" "${MERGE_BASE}" "${VALIDATION_FILE}" | while IFS= read -r FILE
	do
		[[ -f ${FILE} ]] || continue

		if [[ ${FILE} == *source-formatter-suppressions.xml ]]
		then
			git diff --unified=0 "${MERGE_BASE}...HEAD" -- "${FILE}" | awk -v file="${FILE}" '
				/^@@/ {
					split(substr($3, 2), range, ",")

					line = range[1]

					next
				}

				/^\+\+\+/ {
					next
				}

				/^\+/ {
					if (($0 ~ /checks="[^"]*JavaServiceTypesCheck/) || (($0 ~ /checks="[^"]*JavaComponentAnnotationsCheck/) && ($0 ~ /files="\.\*"/))) {
						print file ":" line ": suppresses the multiple service types rule; list the file in the allowed files instead"
					}

					line++
				}
			'

			continue
		fi

		command grep --extended-regexp --quiet --regexp='registerService|service[[:space:]]*=[[:space:]]*\{|AopService' "${FILE}" || continue

		if command grep \
			--extended-regexp \
			--ignore-case \
			--quiet \
			--regexp='^[[:space:]]*(\*[[:space:]]*@generated|@generated\()' \
			"${FILE}"
		then
			continue
		fi

		if command grep --fixed-strings --line-regexp --quiet --regexp="${FILE}" <<< "${ALLOWED}"
		then
			BASE_MESSAGES=$(git show "${MERGE_BASE}:${FILE}" 2> /dev/null | awk "${SCAN}" | sed -e 's/^[^:]*:[0-9]*: //')

			awk "${SCAN}" "${FILE}" | while IFS= read -r FINDING
			do
				command grep --fixed-strings --line-regexp --quiet --regexp="${FINDING#*: }" <<< "${BASE_MESSAGES}" || echo "${FINDING}"
			done

			continue
		fi

		awk "${SCAN}" "${FILE}"
	done
)

printf '%s' "${FINDINGS}"
```

**Judge this from `${FINDINGS}` and never from the exit status**, which carries no verdict in either direction. The loop's status is whatever its last iteration happened to leave behind.

Run the command from `${REPO_ROOT}`. The changed paths are relative to the repository root, so from any directory below it, every file test fails and the check passes without scanning anything.

When `${FINDINGS}` is empty, the branch registers no service object under several service types, so the validation passes.

Otherwise, read the code at each printed line before calling it a finding. A line is not a finding when the branch only renames or moves a file that is in the allowed list; the fix then is to move its entry in the allowed list and in `source.check.JavaServiceTypesCheck.allowedFileNames` to the new path. Every other line is a finding.

When any line is a finding, the validation fails. Report the message below to the developer with one row for each finding, giving the path, the line, and the message as the finding prints them, and return it as the failure note.

```markdown
**A service object is registered under several service types.** Each line below registers one object under more than one service type, or suppresses the rule. Register each object under one service type: split the class into one component per type, or let the code that needs a second type look the object up by its one type, before requesting review. For additional questions, use #t-core-infrastructure on Slack.

| File | Line | Message |
| --- | --- | --- |
| <file> | <line> | <message> |
```

## Time Estimate

~5-20 sec (static, no build).