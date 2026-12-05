package org.zenframework.z8.server.base.table.system;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.zenframework.z8.server.base.query.Query;
import org.zenframework.z8.server.base.table.Table;
import org.zenframework.z8.server.base.table.value.Aggregation;
import org.zenframework.z8.server.base.table.value.BoolField;
import org.zenframework.z8.server.base.table.value.DatespanExpression;
import org.zenframework.z8.server.base.table.value.DatetimeField;
import org.zenframework.z8.server.base.table.value.Expression;
import org.zenframework.z8.server.base.table.value.Field;
import org.zenframework.z8.server.base.table.value.Link;
import org.zenframework.z8.server.base.table.value.StringField;
import org.zenframework.z8.server.base.table.value.TextField;
import org.zenframework.z8.server.config.ServerConfig;
import org.zenframework.z8.server.db.Connection;
import org.zenframework.z8.server.db.ConnectionManager;
import org.zenframework.z8.server.db.FieldType;
import org.zenframework.z8.server.db.sql.SqlToken;
import org.zenframework.z8.server.db.sql.expressions.And;
import org.zenframework.z8.server.db.sql.expressions.Is;
import org.zenframework.z8.server.db.sql.expressions.IsNot;
import org.zenframework.z8.server.db.sql.functions.If;
import org.zenframework.z8.server.db.sql.functions.InVector;
import org.zenframework.z8.server.db.sql.functions.IsNull;
import org.zenframework.z8.server.db.sql.functions.string.EqualsIgnoreCase;
import org.zenframework.z8.server.db.sql.functions.string.Lower;
import org.zenframework.z8.server.engine.ApplicationServer;
import org.zenframework.z8.server.engine.Rmi;
import org.zenframework.z8.server.logs.Trace;
import org.zenframework.z8.server.resources.Resources;
import org.zenframework.z8.server.runtime.IClass;
import org.zenframework.z8.server.runtime.IObject;
import org.zenframework.z8.server.security.Domain;
import org.zenframework.z8.server.types.bool;
import org.zenframework.z8.server.types.date;
import org.zenframework.z8.server.types.datespan;
import org.zenframework.z8.server.types.guid;
import org.zenframework.z8.server.types.integer;
import org.zenframework.z8.server.types.string;
import org.zenframework.z8.server.types.sql.sql_datespan;
import org.zenframework.z8.server.utils.ProxyUtils;

public class Domains extends Table {

	static public string DefaultDomain = new string(Users.displayNames.SystemName + "@" + Rmi.localhost + ":" + ProxyUtils.getPort(((ApplicationServer)ServerConfig.applicationServer()).proxy()));
	static public String TableName = "SystemDomains";

	static public class fieldNames {
		public final static String Name = "Name";
		public final static String Description = "Description";
		public final static String Address = "Id";
		public final static String User = "User";
		public final static String Owner = "Owner";
		public final static String LastMessageAt = "Last message at";
		public final static String LastSendAt = "Last send at";
	}

	static public class strings {
		public final static String Title = "Domains.title";
		public final static String Name = "Domains.name";
		public final static String Address = "Domains.address";
		public final static String User = "Domains.user";
		public final static String UserDescription = "Domains.user.description";
		public final static String Owner = "Domains.owner";
		public final static String LastMessageAt = "Domains.lastMessageAt";
		public final static String LastSendAt = "Domains.lastSendAt";
		public final static String Expiration = "Domains.expiration";
		public final static String IdleTimeout = "Domains.idleTimeout";
		public final static String Description = "Domains.description";

		public final static String UpdateDomains = "Domains.updateDomains";

		public final static String DefaultAddress = "Domains.address.default";
	}

	static public class displayNames {
		public final static String Title = Resources.get(strings.Title);
		public final static String Name = Resources.get(strings.Name);
		public final static String Address = Resources.get(strings.Address);
		public final static String User = Resources.get(strings.User);
		public final static String UserDescription = Resources.get(strings.UserDescription);
		public final static String Owner = Resources.get(strings.Owner);
		public final static String LastMessageAt = Resources.get(strings.LastMessageAt);
		public final static String LastSendAt = Resources.get(strings.LastSendAt);
		public final static String Expiration = Resources.get(strings.Expiration);
		public final static String IdleTimeout = Resources.get(strings.IdleTimeout);
		public final static String Description = Resources.get(strings.Description);

		public final static String UpdateDomains = Resources.get(strings.UpdateDomains);

		public final static String DefaultAddress = Resources.get(strings.DefaultAddress);
	}

	public static class CLASS<T extends Domains> extends Table.CLASS<T> {
		public CLASS() {
			this(null);
		}

		public CLASS(IObject container) {
			super(container);
			setJavaClass(Domains.class);
			setName(TableName);
			setDisplayName(displayNames.Title);
		}

		@Override
		public Object newObject(IObject container) {
			return new Domains(container);
		}
	}

	public static class ExpirationExpression extends DatespanExpression {
		public static class CLASS<T extends ExpirationExpression> extends DatespanExpression.CLASS<T> {
			public CLASS(IObject container) {
				super(container);
				setJavaClass(ExpirationExpression.class);
				setDisplayName(displayNames.Expiration);
			}

			@Override
			public Object newObject(IObject container) {
				return new ExpirationExpression(container);
			}
		}

		public ExpirationExpression(IObject container) {
			super(container);
		}

		public sql_datespan z8_expression() {
			Domains container = (Domains) getContainer();
			return new sql_datespan(new If(container.lastMessageAt.get().sql_date().operatorMore(container.lastSendAt.get().sql_date()), container.now.sql_date().operatorSub(container.lastSendAt.get(IClass.Constructor1).sql_date()), new datespan().sql_datespan()));
		}
	}

	public static class IdleExpression extends DatespanExpression {
		public static class CLASS<T extends IdleExpression> extends DatespanExpression.CLASS<T> {
			public CLASS(IObject container) {
				super(container);
				setJavaClass(IdleExpression.class);
				setDisplayName(displayNames.IdleTimeout);
			}

			@Override
			public Object newObject(IObject container) {
				return new IdleExpression(container);
			}
		}

		public IdleExpression(IObject container) {
			super(container);
		}

		public sql_datespan z8_expression() {
			Domains container = (Domains) getContainer();
			return new sql_datespan(new If(container.lastMessageAt.get().sql_date().operatorMore(container.lastSendAt.get().sql_date()), container.lastMessageAt.get().sql_date().operatorSub(container.lastSendAt.get(IClass.Constructor1).sql_date()), new datespan().sql_datespan()));
		}
	}

	final static public int NameLength = 50;

	static public Domains newInstance() {
		return new Domains.CLASS<Domains>().get();
	}

	public final Users.CLASS<Users> users = new Users.CLASS<Users>(this);

	public final StringField.CLASS<StringField> name = new StringField.CLASS<StringField>(this);
	public final TextField.CLASS<? extends StringField> description = new TextField.CLASS<TextField>(this);
	public final StringField.CLASS<StringField> address = new StringField.CLASS<StringField>(this);
	public final Link.CLASS<Link> userLink = new Link.CLASS<Link>(this);
	public final BoolField.CLASS<BoolField> owner = new BoolField.CLASS<BoolField>(this);
	public final DatetimeField.CLASS<DatetimeField> lastMessageAt = new DatetimeField.CLASS<DatetimeField>(this);
	public final DatetimeField.CLASS<DatetimeField> lastSendAt = new DatetimeField.CLASS<DatetimeField>(this);

	public final DatespanExpression.CLASS<? extends DatespanExpression> expiration = new ExpirationExpression.CLASS<ExpirationExpression>(this);
	public final DatespanExpression.CLASS<? extends DatespanExpression> idleTimeout = new IdleExpression.CLASS<IdleExpression>(this);

	private final date now = new date();

	public Domains(IObject container) {
		super(container);
	}

	@Override
	public void constructor1() {
		userLink.get(IClass.Constructor1).operatorAssign(users);
	}

	@Override
	public void initMembers() {
		super.initMembers();

		objects.add(name);
		objects.add(description);
		objects.add(address);
		objects.add(userLink);
		objects.add(owner);
		objects.add(lastMessageAt);
		objects.add(lastSendAt);
		objects.add(expiration);
		objects.add(idleTimeout);

		objects.add(users);
	}

	@Override
	public void constructor2() {
		super.constructor2();

		users.setIndex("users");

		name.setName(fieldNames.Name);
		name.setIndex("name");
		name.get().length = new integer(NameLength);
		name.setDisplayName(displayNames.Name);

		description.setName(fieldNames.Description);
		description.setIndex("description");
		description.setDisplayName(displayNames.Description);

		address.setIndex("address");
		address.setName(fieldNames.Address);
		address.setDisplayName(displayNames.Address);
		address.get().length = new integer(256);
		address.get().unique = bool.True;

		userLink.setName(fieldNames.User);
		userLink.setIndex("userLink");
		userLink.setExportable(false);

		users.get().name.setDisplayName(displayNames.User);
		users.get().description.setDisplayName(displayNames.UserDescription);

		owner.setIndex("owner");
		owner.setName(fieldNames.Owner);
		owner.setDisplayName(displayNames.Owner);
		owner.setExportable(false);

		lastMessageAt.setIndex("lastMessageAt");
		lastMessageAt.setName(fieldNames.LastMessageAt);
		lastMessageAt.setDisplayName(displayNames.LastMessageAt);
		lastMessageAt.setExportable(false);

		lastSendAt.setIndex("lastSendAt");
		lastSendAt.setName(fieldNames.LastSendAt);
		lastSendAt.setDisplayName(displayNames.LastSendAt);
		lastSendAt.setExportable(false);

		expiration.setIndex("expiration");

		idleTimeout.setIndex("idleTimeout");
	}

	@Override
	public void onNew() {
		super.onNew();

		Field address = this.address.get();
		if (!address.changed())
			address.set(new string(displayNames.DefaultAddress + address.getSequencer().next()));
	}

	public Domain getDomain(String domain) {
		Field address = this.address.get();
		Field user = this.userLink.get();
		Field owner = this.owner.get();

		SqlToken where = new EqualsIgnoreCase(address, domain);

		if(!readFirst(Arrays.<Field>asList(address, user, owner), where))
			return Domain.system();

		return new Domain(address.string(), user.guid(), owner.bool());
	}

	public boolean isOwner(String domain) {
		Field owner = this.owner.get();
		Field address = this.address.get();

		SqlToken isOwner = new Is(owner);
		SqlToken addressEq = new EqualsIgnoreCase(address, domain);
		SqlToken where = new And(isOwner, addressEq);

		return count(where) == 1;
	}

	public Collection<Domain> getLocalDomains() {
		Field address = this.address.get();
		Field user = userLink.get();
		Field owner = this.owner.get();

		read(Arrays.<Field>asList(address, user, owner), new Is(owner));

		Collection<Domain> domains = new ArrayList<Domain>();

		domains.add(Domain.system());

		while (next()) {
			Domain domain = new Domain(address.string(), user.guid(), owner.bool());
			domains.add(domain);
		}

		close();

		return domains;
	}

	public Collection<String> getAddresses() {
		Collection<Domain> domains = getLocalDomains();

		Collection<String> result = new ArrayList<String>();

		for(Domain domain : domains)
			result.add(domain.getAddress());

		return result;
	}

	public List<String> getAddressesWithPendingWork(int limit, Collection<String> activeAddresses) {
		if (limit <= 0)
			return Collections.emptyList();

		List<string> excluded = new ArrayList<string>(activeAddresses.size());
		for (String activeAddress : activeAddresses)
			excluded.add(new string(activeAddress));

		MessageQueue messages = MessageQueue.newInstance();
		TransportQueue transports = TransportQueue.newInstance();
		Set<String> pending = readPendingAddresses(messages.address.get(), messages.processing.get(), excluded);
		pending.addAll(readPendingAddresses(transports.address.get(), transports.processed.get(), excluded));
		if (pending.isEmpty())
			return Collections.emptyList();

		Map<String, Long> lastSendTimes = readLastSendTimes(pending, limit);
		boolean roomForNewDomains = lastSendTimes.size() < limit;
		Comparator<String> byLastSend = Comparator.comparingLong(
				value -> lastSendTimes.getOrDefault(value.toLowerCase(Locale.ROOT), date.Min.getTicks()));
		return pending.stream()
				.filter(value -> roomForNewDomains || lastSendTimes.containsKey(value.toLowerCase(Locale.ROOT)))
				.sorted(byLastSend.thenComparing(Comparator.naturalOrder()))
				.limit(limit)
				.collect(Collectors.toList());
	}

	private Set<String> readPendingAddresses(StringField address, BoolField state, List<string> excluded) {
		Query queue = address.owner();
		queue.setConnection(getConnection());
		List<Field> fields = Collections.<Field>singletonList(address);
		SqlToken where = new And(new IsNot(state), address.notInVector(excluded));
		Set<String> pending = new HashSet<String>();

		address.aggregation = Aggregation.Distinct;
		try {
			if (!queue.aggregate(fields, where))
				return pending;

			@SuppressWarnings("unchecked")
			Collection<string> addresses = address.z8_array();
			for (string value : addresses) {
				if (!value.isEmpty())
					pending.add(value.get());
			}
		} finally {
			queue.close();
		}
		return pending;
	}

	private Map<String, Long> readLastSendTimes(Set<String> pending, int limit) {
		Set<string> domainNames = new HashSet<string>();
		for (String value : pending)
			domainNames.add(new string(value.toLowerCase(Locale.ROOT)));

		Expression domainName = new Expression(new Lower(address.get()), FieldType.String);
		DatetimeField lastSend = lastSendAt.get();
		Expression sendTime = new Expression(new If(new IsNull(lastSend), date.Min.sql_date(), lastSend.sql_date()), FieldType.Datetime);
		List<Field> order = Arrays.<Field>asList(sendTime, domainName);
		Map<String, Long> times = new HashMap<String, Long>();
		read(order, order, Collections.<Field>singletonList(domainName), new InVector(domainName, domainNames), null, 0, limit);
		while (next())
			times.put(domainName.string().get(), sendTime.date().getTicks());

		return times;
	}

	public Set<String> getNonUpdated() {
		Set<String> result = new HashSet<String>();
		StringField address = this.address.get();

		read(Arrays.asList(address), lastMessageAt.get().sql_date().operatorEqu(date.Min.sql_date()));

		while (next())
			result.add(address.get().get());

		close();

		return result;
	}

	public void updateLastMessage(String domain, date value) {
		updateLastMessage(Arrays.asList(domain), value);
	}

	public void updateLastMessage(Collection<String> domains, date value) {
		updateDatetimeField(domains, lastMessageAt.get(), value);
	}

	public void updateLastSend(String domain, date value) {
		updateLastSend(Arrays.asList(domain), value);
	}

	public void updateLastSend(Collection<String> domains, date value) {
		updateDatetimeField(domains, lastSendAt.get(), value);
	}

	public void updateDomains() {
		Set<String> nonUpdated = getNonUpdated();

		if (nonUpdated.isEmpty())
			return;

		long start = java.lang.System.currentTimeMillis();

		Trace.logEvent("Update domains dates...");

		Map<String, date> dates = MessageQueue.newInstance().getLastMessageDates(nonUpdated);
		DatetimeField lastMessageAt = this.lastMessageAt.get();
		StringField address = this.address.get();

		for (Map.Entry<String, date> entry : dates.entrySet()) {
			lastMessageAt.set(entry.getValue());
			update(address.sql_string().operatorEqu(new string(entry.getKey()).sql_string()));
		}

		Trace.logEvent("Update domains dates finished in " + (java.lang.System.currentTimeMillis() - start) + "ms");
	}

	private void updateDatetimeField(Collection<String> domains, DatetimeField field, date value) {
		Map<string, guid> map = readDomains(domains);

		Connection connection = ConnectionManager.get();

		try {
			connection.beginTransaction();

			for (Map.Entry<string, guid> entry : map.entrySet()) {
				field.set(value);
				if (entry.getValue() != null) {
					update(entry.getValue());
				} else {
					name.get().set(entry.getKey());
					address.get().set(entry.getKey());
					create();
				}
			}

			connection.commit();
		} catch (Throwable e) {
			connection.rollback();
			Trace.logError("Can't update domains [" + domains + "] field '" + field.name() + "'", e);
		}
	}

	private Map<string, guid> readDomains(Collection<String> domains) {
		Map<string, guid> result = new HashMap<string, guid>();

		for (String domain : domains)
			result.put(new string(domain.toLowerCase()), null);

		read(Arrays.asList(primaryKey(), address.get()), new InVector(new Lower(address.get()), result.keySet()));

		while (next())
			result.put(address.get().get(), recordId());

		close();

		return result;
	}

}
