create sequence purchase_order_number_seq start with 1 increment by 1;
create sequence goods_receipt_number_seq start with 1 increment by 1;

create table purchase_orders (
    id uuid primary key,
    po_number varchar(40) not null unique,
    purchase_request_id uuid not null unique,
    supplier_id uuid not null,
    supplier_name_snapshot varchar(250) not null,
    supplier_code_snapshot varchar(40) not null,
    currency varchar(3) not null,
    total_amount numeric(19,2) not null check (total_amount >= 0),
    expected_delivery_date date not null,
    status varchar(30) not null check (status in ('CREATED','ISSUED','ACKNOWLEDGED','PARTIALLY_RECEIVED','RECEIVED','CLOSED','CANCELLED')),
    procurement_sync_status varchar(20) not null check (procurement_sync_status in ('SYNCED','PENDING')),
    created_by varchar(254) not null,
    issued_by varchar(254),
    acknowledged_by varchar(254),
    cancelled_by varchar(254),
    closed_by varchar(254),
    cancellation_reason varchar(1000),
    issued_at timestamptz,
    acknowledged_at timestamptz,
    closed_at timestamptz,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);

create table purchase_order_items (
    id uuid primary key,
    purchase_order_id uuid not null references purchase_orders(id) on delete cascade,
    source_request_item_id uuid not null,
    description varchar(500) not null,
    quantity numeric(19,4) not null check (quantity > 0),
    unit varchar(30) not null,
    unit_price numeric(19,2) not null check (unit_price >= 0),
    total numeric(19,2) not null check (total >= 0),
    received_quantity numeric(19,4) not null default 0 check (received_quantity >= 0 and received_quantity <= quantity)
);

create table goods_receipts (
    id uuid primary key,
    receipt_number varchar(40) not null unique,
    purchase_order_id uuid not null references purchase_orders(id) on delete cascade,
    received_by varchar(254) not null,
    received_at timestamptz not null,
    notes varchar(1000),
    status varchar(20) not null check (status in ('RECORDED')),
    created_at timestamptz not null
);

create table goods_receipt_items (
    id uuid primary key,
    goods_receipt_id uuid not null references goods_receipts(id) on delete cascade,
    purchase_order_item_id uuid not null references purchase_order_items(id),
    quantity_received numeric(19,4) not null check (quantity_received > 0),
    notes varchar(1000)
);

create table invoice_records (
    id uuid primary key,
    purchase_order_id uuid not null references purchase_orders(id) on delete cascade,
    invoice_number varchar(100) not null,
    invoice_date date not null,
    amount numeric(19,2) not null check (amount >= 0),
    currency varchar(3) not null,
    storage_object_name varchar(700),
    original_file_name varchar(255),
    content_type varchar(150),
    size_bytes bigint,
    uploaded_by varchar(254) not null,
    created_at timestamptz not null,
    unique (purchase_order_id, invoice_number)
);

create index idx_orders_status on purchase_orders(status);
create index idx_orders_supplier on purchase_orders(supplier_id);
create index idx_orders_created_at on purchase_orders(created_at desc);
create index idx_orders_sync on purchase_orders(procurement_sync_status, updated_at);
create index idx_order_items_order on purchase_order_items(purchase_order_id);
create index idx_receipts_order on goods_receipts(purchase_order_id, received_at desc);
create index idx_receipt_items_receipt on goods_receipt_items(goods_receipt_id);
create index idx_invoices_order on invoice_records(purchase_order_id, created_at desc);
